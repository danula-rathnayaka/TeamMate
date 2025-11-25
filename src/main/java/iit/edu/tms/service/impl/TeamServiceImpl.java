package iit.edu.tms.service.impl;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationError;
import iit.edu.tms.model.*;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.TeamScore;
import iit.edu.tms.service.result.ValidationResult;
import iit.edu.tms.util.CLIInputHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TeamServiceImpl implements TeamService {
    private final ParticipantRepository participantRepository;
    private final TeamCSVRepository teamCSVRepository;

    public TeamServiceImpl(ParticipantRepository participantRepository, TeamCSVRepository teamCSVRepository) {
        this.participantRepository = participantRepository;
        this.teamCSVRepository = teamCSVRepository;
    }

    @Override
    public TeamFormationResult formTeams(Integer teamSize, ValidationResult report, FormationOptions opts, int maxSameGamePerTeam, OrganizerSession session) throws TeamFormationError {
        if (!session.isAuthenticated()) {
            throw new TeamFormationError("Organizer authentication required");
        }
        if (report.getParticipants().isEmpty())
            throw new TeamFormationError("No participants found");
        if (teamSize == null || teamSize <= 0) throw new TeamFormationError("Team size must be > 0");

        List<Team> teams = IntStream.range(1, report.getNumTeams() + 1)
                .mapToObj(i -> new Team("Team-%d".formatted(i)))
                .toList();

        Map<PersonalityType, List<Participant>> byPersonality = groupByPersonality(report.getParticipants());
        List<Participant> leaders = new ArrayList<>(byPersonality.getOrDefault(PersonalityType.LEADER, Collections.emptyList()));
        leaders.sort(Comparator.comparingInt(Participant::getSkillLevel).reversed());

        placeLeaders(leaders, teams, maxSameGamePerTeam, opts.isAllowExtraLeaders());

        Map<String, List<Participant>> tiers = categorizeBySkill(byPersonality.entrySet().stream()
                .filter(entry -> entry.getKey() != PersonalityType.LEADER)
                .flatMap(entry -> entry.getValue().stream())
                .toList());
        LinkedList<Participant> fillQueue = interleaveTiers(tiers.get("high"), tiers.get("mid"), tiers.get("low"));

        PriorityQueue<Team> heap = new PriorityQueue<>();
        heap.addAll(teams);

        ExecutorService pool = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
        List<Participant> remainderList = new ArrayList<>();

        while (!fillQueue.isEmpty()) {
            Participant p = fillQueue.poll();
            double globalAvgSkill = report.getParticipants().stream()
                    .mapToDouble(Participant::getSkillLevel)
                    .average()
                    .orElse(0.0);
            Team best = findBestTeamParallel(pool, new ArrayList<>(heap), p, teamSize, maxSameGamePerTeam, globalAvgSkill);
            if (best != null) {
                best.addMember(p);
                heap.remove(best);
                heap.offer(best);
                System.out.println("  Added " + p.getName() + " (" + p.getPersonalityType() + ", skill " + p.getSkillLevel() + ") -> " + best.getId());
            } else {
                System.out.println("  Added " + p.getName() + " to remainder list (" + p.getPersonalityType() + ", skill " + p.getSkillLevel() + ")");
                remainderList.add(p);
            }
        }

        if (opts.getRemainderPolicy() == RemainderPolicy.AUTO_DISTRIBUTE) {
            for (Participant p : new ArrayList<>(remainderList)) {
                Team t = teams.stream()
                        .min(Comparator.comparingInt(Team::getSize))
                        .orElse(teams.getFirst());
                if (t != null && canAddByGameCapRelaxed(t, p, maxSameGamePerTeam, opts.isRelaxGameCap())) {
                    t.addMember(p);
                    System.out.println("  Auto distributed remainder " + p.getName() + " -> " + t.getId());
                    remainderList.remove(p);
                }
            }
        } else if (opts.getRemainderPolicy() == RemainderPolicy.PROMPT_PER_ITEM) {
            handleRemainderParticipants(remainderList, teams, maxSameGamePerTeam, opts);
        }

        pool.shutdownNow();

        return new TeamFormationResult(teams, remainderList);
    }

    @Override
    public ValidationResult validateDataset(int teamSize) throws TeamFormationError {
        ValidationResult report = new ValidationResult();
        List<Participant> participants = participantRepository.getAllParticipants();
        if (participants.isEmpty()) throw new TeamFormationError("No participants found");

        // Store initial records of the report
        report.setTotal(participants.size());
        report.setNumTeams(Math.max(1, participants.size() / teamSize));
        report.setTeamSize(teamSize);
        report.setParticipants(participants);

        // Maps to count occurrences of each enum type
        Map<PersonalityType, Long> prersonalityCount = new EnumMap<>(PersonalityType.class);
        Map<RoleType, Long> roleCount = new EnumMap<>(RoleType.class);
        Map<GameType, Long> gameCount = new EnumMap<>(GameType.class);

        // Count occurrences for each participant
        for (Participant p : participants) {
            // Count personality type
            prersonalityCount.merge(p.getPersonalityType(), 1L, Long::sum);

            // Count role
            roleCount.merge(p.getRole(), 1L, Long::sum);

            // Count game
            gameCount.merge(p.getGame(), 1L, Long::sum);
        }

        // Ensure all enum values are represented, even if count = 0
        for (PersonalityType pt : PersonalityType.values()) {
            prersonalityCount.putIfAbsent(pt, 0L);
        }
        for (RoleType rt : RoleType.values()) {
            roleCount.putIfAbsent(rt, 0L);
        }
        for (GameType gt : GameType.values()) {
            gameCount.putIfAbsent(gt, 0L);
        }

        // Store detailed counts in the report
        report.setLeaders(prersonalityCount.getOrDefault(PersonalityType.LEADER, 0L));
        report.setThinkers(prersonalityCount.getOrDefault(PersonalityType.THINKER, 0L));
        report.setBalanced(prersonalityCount.getOrDefault(PersonalityType.BALANCED, 0L));
        report.setObservers(prersonalityCount.getOrDefault(PersonalityType.OBSERVER, 0L));

        // Include role and game distributions
        report.setRoleCounts(roleCount);
        report.setGameCounts(gameCount);

        // Calculate how many participants are left over after forming full teams
        report.setLeftover(report.getTotal() - (report.getNumTeams() * report.getTeamSize()));

        // Return the completed validation report
        return report;
    }

    @Override
    public FormationOptions askUserForFormationOptions(ValidationResult report) {
        FormationOptions opts = new FormationOptions();
        List<String> warnings = report.getWarnings();

        if (warnings.isEmpty()) {
            System.out.println("Validation Success. Proceeding with default constraints.");
            return opts;
        }

        System.out.println("\nValidation Warnings (detailed):");
        for (int i = 0; i < warnings.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + warnings.get(i));
        }

        if (report.getLeaders() < report.getNumTeams()) {
            System.out.println("\nNot enough Leaders (" + report.getLeaders() + " < " + report.getNumTeams() + "). How do you want to proceed?");
            System.out.println("[1] Allow some teams to have NO leader");
            System.out.println("[2] Abort and fix data");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
            if ("1".equals(choice)) {
                opts.setAllowTeamsWithoutLeader(true);
            } else {
                opts.setProceed(false);
                return opts;
            }
        } else if (report.getLeaders() > report.getNumTeams()) {
            System.out.println("\nMore Leaders (" + report.getLeaders() + ") than teams (" + report.getNumTeams() + "). How to handle extra leaders?");
//            System.out.println("[1] Treat extras as normal participants");
            System.out.println("[1] Allow up to many leaders per team");
            System.out.println("[2] Abort and update dataset");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
            if ("2".equals(choice)) {
                opts.setProceed(false);
                return opts;
            }
            opts.setAllowExtraLeaders(true);
        }

        Map<RoleType, String> roleShortages = report.roleShortageMessages();
        if (!roleShortages.isEmpty()) {
            System.out.println("\nRole distribution issues detected:");
            roleShortages.forEach((r, msg) -> System.out.println("  - " + msg));
            System.out.println("Options:");
            System.out.println("[1] Proceed with soft constraints");
            System.out.println("[2] Abort and update dataset");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
            if ("2".equals(choice)) {
                opts.setProceed(false);
                return opts;
            }
        }

        if (report.getGameCounts() != null && !report.getGameCounts().isEmpty()) {
            long maxFreq = report.getGameCounts().values().stream().mapToLong(Long::longValue).max().orElse(0L);
            if (maxFreq > report.getTotal() * 0.6) {
                System.out.println("\nHigh concentration detected in one game (" + maxFreq + " players >60%).");
                System.out.println("[1] Enforce strict game cap");
                System.out.println("[2] Relax game cap");
                String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
                opts.setRelaxGameCap("2".equals(choice));
            }
        }

        if (report.getLeftover() != 0) {
            System.out.println("\nLeftover participants after exact division: " + report.getLeftover());
            System.out.println("Options:");
            System.out.println("[1] Auto-distribute leftovers");
            System.out.println("[2] Prompt per leftover");
            System.out.println("[3] Keep unassigned for manual handling");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2/3: ", s -> s.matches("[1-3]"), "Invalid choice. Enter 1, 2, or 3.");
            opts.setRemainderPolicy(switch (choice) {
                case "1" -> RemainderPolicy.AUTO_DISTRIBUTE;
                case "2" -> RemainderPolicy.PROMPT_PER_ITEM;
                default -> RemainderPolicy.KEEP_UNASSIGNED;
            });
        }

        System.out.println("Custom Options:");
        System.out.println("Allow extra leaders:       " + (opts.isAllowExtraLeaders() ? "Yes" : "No"));
        System.out.println("Allow teams without leader:" + (opts.isAllowTeamsWithoutLeader() ? "Yes" : "No"));
        System.out.println("Relax game cap:            " + (opts.isRelaxGameCap() ? "Yes" : "No"));
        System.out.println("Remainder policy:          " + opts.getRemainderPolicy());

        return opts;
    }

    public int computeGameCap(ValidationResult report, int teamSize, FormationOptions opts) {
        int cap = Math.min(2, teamSize); // TODO: Check only 2 min
        long maxFreq = report.getGameCounts().values().stream().mapToLong(Long::longValue).max().orElse(0L);
        if (opts.isRelaxGameCap()) {
            cap = Math.min(teamSize, Math.max(cap, 3));
        } else {
            if (maxFreq > report.getTotal() * 0.6) {
                cap = Math.min(teamSize, cap);
            }
        }
        return cap;
    }

    private Map<PersonalityType, List<Participant>> groupByPersonality(List<Participant> participants) {
        Map<PersonalityType, List<Participant>> grouped = participants.stream()
                .collect(Collectors.groupingBy(Participant::getPersonalityType));

        // Sort each group by skill level (descending)
        grouped.replaceAll((type, list) ->
                list.stream()
                        .sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed())
                        .toList()
        );

        return grouped;
    }

    private Map<String, List<Participant>> categorizeBySkill(List<Participant> participants) {
        List<Participant> high = new ArrayList<>();
        List<Participant> mid = new ArrayList<>();
        List<Participant> low = new ArrayList<>();

        for (Participant p : participants) {
            if (p.getSkillLevel() >= 8) high.add(p);
            else if (p.getSkillLevel() >= 5) mid.add(p);
            else low.add(p);
        }

        Map<String, List<Participant>> tiers = new HashMap<>();
        tiers.put("high", high);
        tiers.put("mid", mid);
        tiers.put("low", low);
        tiers.values().forEach(list -> Collections.shuffle(list, new Random()));
        return tiers;
    }

    private boolean canAddByGameCap(Team t, Participant p, int maxSameGamePerTeam) {
        long sameGameCount = t.getMembers().stream().filter(m -> m.getGame() == p.getGame()).count();
        return sameGameCount < maxSameGamePerTeam;
    }

    private LinkedList<Participant> interleaveTiers(List<Participant> high, List<Participant> mid, List<Participant> low) {
        LinkedList<Participant> q = new LinkedList<>();
        int max = Math.max(Math.max(high.size(), mid.size()), low.size());
        for (int i = 0; i < max; i++) {
            if (i < high.size()) q.add(high.get(i));
            if (i < low.size()) q.add(low.get(i));
            if (i < mid.size()) q.add(mid.get(i));
        }
        return q;
    }

    private Set<String> placeLeaders(
            List<Participant> leaders, List<Team> teams, int maxSameGamePerTeam, boolean isAllowExtraLeaders
    ) {
        int maxLeadersPerTeam = isAllowExtraLeaders ? (int) Math.ceil((double) leaders.size() / teams.size()) : 1;
        Set<String> alreadyPlacedIds = new HashSet<>();

        // Shuffle leaders so assignment is randomized but fair
        Collections.shuffle(leaders, new Random());

        int numLeaders = leaders.size();

        // --- Step 1: Distribute one leader per team ---
        int leadersPlaced = 0;
        for (int i = 0; i < Math.min(teams.size(), numLeaders); i++) {
            Team team = teams.get(i);
            Participant leader = leaders.get(i);

            if (canAddByGameCap(team, leader, maxSameGamePerTeam)) {
                team.addMember(leader);
                alreadyPlacedIds.add(leader.getId());
                leadersPlaced++;
                System.out.println("  Leader " + leader.getName() + " -> " + team.getId());
            } else {
                System.out.println("  Could not place leader " + leader.getName() +
                        " in team " + team.getId() + " due to game cap.");
            }
        }

        // --- Step 2: Handle leftover leaders ---
        List<Participant> leftovers = leaders.subList(leadersPlaced, numLeaders);

        if (leftovers.isEmpty()) {
            System.out.println("All leaders placed successfully.");
            return alreadyPlacedIds;
        }

        System.out.println("Leftover leaders: " + leftovers.size());

        for (Participant leader : leftovers) {
            // Find a team that can still take another leader (under maxLeadersPerTeam)
            Optional<Team> available = teams.stream()
                    .filter(t -> t.getLeaderCount() < maxLeadersPerTeam)
                    .filter(t -> canAddByGameCap(t, leader, maxSameGamePerTeam))
                    .findFirst();

            if (available.isPresent()) {
                Team t = available.get();
                t.addMember(leader);
                alreadyPlacedIds.add(leader.getId());
                System.out.println("  Extra leader " + leader.getName() + " -> " + t.getId());
            } else {
                // If no valid team, try smallest team fallback
                Team fallback = teams.stream()
                        .min(Comparator.comparingInt(Team::getSize))
                        .orElse(teams.getFirst());
                if (canAddByGameCap(fallback, leader, maxSameGamePerTeam)) {
                    fallback.addMember(leader);
                    alreadyPlacedIds.add(leader.getId());
                    System.out.println("  Fallback leader placement " + leader.getName() +
                            " -> " + fallback.getId());
                } else {
                    System.out.println("  Could not place extra leader " + leader.getName() +
                            " due to game caps.");
                }
            }
        }
        return alreadyPlacedIds;
    }

    private Team findBestTeamParallel(
            ExecutorService pool,
            List<Team> teamsSnapshot,
            Participant p,
            int teamSize,
            int maxSameGamePerTeam,
            double globalAvgSkill) throws TeamFormationError {

        List<Callable<TeamScore>> tasks = new ArrayList<>();
        for (Team t : teamsSnapshot) {
            tasks.add(() -> new TeamScore(t, scoreTeamIfAdd(t, p, teamSize, maxSameGamePerTeam, globalAvgSkill)));
        }

        try {
            List<Future<TeamScore>> futures = pool.invokeAll(tasks);
            TeamScore best = null;

            for (Future<TeamScore> f : futures) {
                TeamScore st = f.get();
                if (st.score() <= Double.NEGATIVE_INFINITY / 2) continue;
                if (best == null || st.score() > best.score()) best = st;
            }

            return best == null ? null : best.team();

        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new TeamFormationError(
                    "Thread interrupted while computing best team for participant '" + p.getName() + "'. " +
                            "Team assignment process aborted.", ie);
        } catch (ExecutionException ee) {
            Throwable cause = ee.getCause();
            String causeMsg = (cause != null && cause.getMessage() != null)
                    ? cause.getMessage()
                    : "Unknown internal error";
            throw new TeamFormationError(
                    "An error occurred while evaluating team scores in parallel for participant '"
                            + p.getName() + "'. "
                            + "Possible cause: " + causeMsg, ee);
        } catch (Exception e) {
            throw new TeamFormationError(
                    "Unexpected error during parallel team scoring for participant '"
                            + p.getName() + "' across " + teamsSnapshot.size() + " teams.", e);
        }
    }

    private double scoreTeamIfAdd(Team t, Participant p, int teamSize, int maxSameGamePerTeam, double globalAvgSkill) {
        // --- Hard constraints ---
        if (t.getSize() >= teamSize) return Double.NEGATIVE_INFINITY;
        long sameGameCount = t.getMembers().stream()
                .filter(m -> m.getGame() == p.getGame())
                .count();
        if (sameGameCount >= maxSameGamePerTeam) return Double.NEGATIVE_INFINITY;

        // --- Size score ---
        // Smaller teams get higher preference (to balance sizes)
        double sizeScore = (teamSize - t.getSize()) / (double) teamSize;

        // --- Skill balance score ---
        // Compute what team avg skill would become if this participant joins
        double newAvgSkill = ((t.getAvgSkill() * t.getSize()) + p.getSkillLevel()) / (t.getSize() + 1);

        // Measure how close the new average is to the global average
        // If closer, it's a good addition
        double oldDiff = Math.abs(t.getAvgSkill() - globalAvgSkill);
        double newDiff = Math.abs(newAvgSkill - globalAvgSkill);
        double improvement = oldDiff - newDiff;

        // Convert improvement to positive score (higher is better)
        // If newDiff is smaller (closer to global average), improvement > 0
        double skillScore = 0.5 + improvement; // baseline 0.5 prevents negatives
        if (skillScore < 0) skillScore = 0;    // clamp lower bound
        if (skillScore > 1) skillScore = 1;    // clamp upper bound

        // --- Role diversity score ---
        Set<String> rolesBefore = t.getMembers().stream()
                .map(m -> m.getRole().name())
                .collect(Collectors.toSet());
        int uniqueRolesAfter = new HashSet<>(rolesBefore) {{
            add(p.getRole().name());
        }}.size();
        // The more unique roles, the better (cap at 3)
        double roleScore = Math.min(1.0, uniqueRolesAfter / 3.0);

        // --- Team balance score (prefer even distribution of members) ---
        double sizeBalancePenalty = Math.abs((t.getSize() + 1) - (teamSize / 2.0)) / (double) teamSize;
        double balanceScore = 1.0 - sizeBalancePenalty;

        // --- Random tie-breaker to add slight variety ---
        double rand = new Random().nextDouble() * 0.05;

        // --- Weighted total ---
        // Adjust weights depending on your priorities
        double score = (0.35 * sizeScore)
                + (0.40 * skillScore)   // prioritize skill balance
                + (0.20 * roleScore)
                + (0.05 * balanceScore)
                + rand;

        return score;
    }

    private boolean canAddByGameCapRelaxed(Team t, Participant p, int maxSameGamePerTeam, boolean relax) {
        long sameGameCount = t.getMembers().stream().filter(m -> m.getGame() == p.getGame()).count();
        return sameGameCount < (relax ? maxSameGamePerTeam + 1 : maxSameGamePerTeam);
    }

    private void handleRemainderParticipants(
            List<Participant> remainderList,
            List<Team> teams,
            int maxSameGamePerTeam,
            FormationOptions opts) {
        System.out.println("\n=== Manual Remainder Assignment ===");
        System.out.println("You chose to review leftover participants one by one.\n");

        for (Iterator<Participant> it = remainderList.iterator(); it.hasNext(); ) {
            Participant p = it.next();

            System.out.println("\n--------------------------------------------");
            System.out.println("Leftover Participant Details:");
            System.out.println("  Name:  " + p.getName());
            System.out.println("  Skill: " + p.getSkillLevel());
            System.out.println("  Role:  " + p.getRole());
            System.out.println("  Game:  " + p.getGame());
            System.out.println("--------------------------------------------");

            System.out.println("Options:");
            System.out.println("[1] Add to the smallest team");
            System.out.println("[2] Skip (keep unassigned for manual handling)");

            String choice = CLIInputHandler.getValidatedInput(
                    "Enter choice (1/2): ",
                    s -> s.equals("1") || s.equals("2"),
                    "Invalid input. Please enter 1 or 2."
            );

            if ("1".equals(choice)) {
                Team target = teams.stream()
                        .min(Comparator.comparingInt(Team::getSize))
                        .orElse(null);

                if (target != null &&
                        canAddByGameCapRelaxed(target, p, maxSameGamePerTeam, opts.isRelaxGameCap())) {
                    target.addMember(p);
                    System.out.println("Successfully added " + p.getName()
                            + " to " + target.getId());
                    it.remove();
                } else {
                    System.out.println("Could not assign " + p.getName()
                            + " due to game cap or team constraints.");
                }
            } else {
                System.out.println("Skipped " + p.getName() + " (left unassigned).");
            }
        }

        if (remainderList.isEmpty()) {
            System.out.println("\nAll leftover participants have been successfully distributed.");
        } else {
            System.out.println("\nℹRemaining unassigned participants: " + remainderList.size());
        }
    }

    public List<Team> optimizeTeamSkillBalance(
            List<Team> teams,
            int teamSize,
            int maxSameGamePerTeam,
            int maxIter,
            double targetGap,
            int K
    ) {
        if (teams == null || teams.size() < 2) return teams;
        if (K < 1) K = 3;
        final int NO_IMPROVE_LIMIT = 5;

        int iter = 0;
        int noImproveCount = 0;

        // Helper to compute gap
        var computeGap = (Runnable) () -> {
        };
        while (iter < maxIter) {
            iter++;

            // compute min and max team averages
            Team strongest = Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill));
            Team weakest = Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill));
            double maxAvg = strongest.getAvgSkill();
            double minAvg = weakest.getAvgSkill();
            double gap = maxAvg - minAvg;


            if (gap <= targetGap) {
                break;
            }

            boolean applied = false;

            // --- Greedy candidate pair (non-leaders preferred) ---
            Participant strongCandidate = strongest.getMembers().stream()
                    .filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                    .min(Comparator.comparingInt(Participant::getSkillLevel))
                    .orElse(null);

            Participant weakCandidate = weakest.getMembers().stream()
                    .filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                    .max(Comparator.comparingInt(Participant::getSkillLevel))
                    .orElse(null);

            if (strongCandidate != null && weakCandidate != null) {
                // simulate swap
                boolean strongOk = strongest.getMembers().stream().filter(m -> m.getGame() == weakCandidate.getGame()).count()
                        <= maxSameGamePerTeam;
                boolean weakOk = weakest.getMembers().stream().filter(m -> m.getGame() == strongCandidate.getGame()).count()
                        <= maxSameGamePerTeam;

                if (strongOk && weakOk) {
                    double newStrongAvg = recalcAvgAfterSwap(strongest, strongCandidate, weakCandidate);
                    double newWeakAvg = recalcAvgAfterSwap(weakest, weakCandidate, strongCandidate);
                    double newGap = Math.abs(newStrongAvg - newWeakAvg);

                    if (newGap < gap) {
                        // perform swap
                        strongest.removeMember(strongCandidate);
                        weakest.removeMember(weakCandidate);
                        strongest.addMember(weakCandidate);
                        weakest.addMember(strongCandidate);
                        applied = true;
                        noImproveCount = 0;
                    }
                }
            }

            // --- If greedy fails, try bounded exhaustive search within top-K/bottom-K candidates ---
            if (!applied) {
                // collect candidate lists (prefer non-leaders)
                List<Participant> strongCandidates = strongest.getMembers().stream()
                        .sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed()) // highest first (we want high -> move out)
                        .filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                        .limit(K)
                        .toList();

                List<Participant> weakCandidates = weakest.getMembers().stream()
                        .sorted(Comparator.comparingInt(Participant::getSkillLevel)) // lowest first (we want low -> move out)
                        .filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                        .limit(K)
                        .toList();

                // fallback: if either empty, include leaders as last resort
                if (strongCandidates.isEmpty()) strongCandidates = strongest.getMembers().stream()
                        .sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed()).limit(K).toList();
                if (weakCandidates.isEmpty()) weakCandidates = weakest.getMembers().stream()
                        .sorted(Comparator.comparingInt(Participant::getSkillLevel)).limit(K).toList();

                double bestImprovement = 0.0;
                Participant bestFromStrong = null;
                Participant bestFromWeak = null;
                double bestNewGap = gap;

                for (Participant sCand : strongCandidates) {
                    for (Participant wCand : weakCandidates) {
                        // skip same person
                        if (sCand.getId().equals(wCand.getId())) continue;

                        // quick hard constraints
                        long strongSameGame = strongest.getMembers().stream().filter(m -> m.getGame() == wCand.getGame()).count();
                        long weakSameGame = weakest.getMembers().stream().filter(m -> m.getGame() == sCand.getGame()).count();
                        if (strongSameGame > maxSameGamePerTeam || weakSameGame > maxSameGamePerTeam) continue;

                        double newStrongAvg = recalcAvgAfterSwap(strongest, sCand, wCand);
                        double newWeakAvg = recalcAvgAfterSwap(weakest, wCand, sCand);
                        double candidateGap = Math.abs(newStrongAvg - newWeakAvg);
                        double improvement = gap - candidateGap;

                        if (improvement > bestImprovement) {
                            bestImprovement = improvement;
                            bestFromStrong = sCand;
                            bestFromWeak = wCand;
                            bestNewGap = candidateGap;
                        }
                    }
                }

                if (bestImprovement > 0.0001 && bestFromStrong != null && bestFromWeak != null) {
                    // apply best found pair
                    strongest.removeMember(bestFromStrong);
                    weakest.removeMember(bestFromWeak);
                    strongest.addMember(bestFromWeak);
                    weakest.addMember(bestFromStrong);
                    applied = true;
                    noImproveCount = 0;
                }
            }

            // --- Optional 3-way rotation fallback (cheap attempt) ---
            if (!applied) {
                // pick next worst/next best teams
                List<Team> sortedByAvg = new ArrayList<>(teams);
                sortedByAvg.sort(Comparator.comparingDouble(Team::getAvgSkill));
                if (sortedByAvg.size() >= 3) {
                    Team t1 = sortedByAvg.get(0);  // weakest
                    Team t2 = sortedByAvg.get(sortedByAvg.size() / 2); // mid
                    Team t3 = sortedByAvg.get(sortedByAvg.size() - 1);  // strongest

                    // pick simple rotation candidates (non-leaders preferred)
                    Participant a = t3.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                            .min(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);
                    Participant b = t2.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                            .min(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);
                    Participant c = t1.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER)
                            .max(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);

                    if (a != null && b != null && c != null) {
                        // simulate rotation t3(a)->t2, t2(b)->t1, t1(c)->t3 and ensure game caps OK
                        boolean ok1 = t2.getMembers().stream().filter(m -> m.getGame() == a.getGame()).count() <= maxSameGamePerTeam;
                        boolean ok2 = t1.getMembers().stream().filter(m -> m.getGame() == b.getGame()).count() <= maxSameGamePerTeam;
                        boolean ok3 = t3.getMembers().stream().filter(m -> m.getGame() == c.getGame()).count() <= maxSameGamePerTeam;
                        if (ok1 && ok2 && ok3) {
                            // compute new extremes roughly (cheap check using recalcAvgAfterSwap)
                            double t3New = recalcAvgAfterSwap(t3, a, c);
                            double t2New = recalcAvgAfterSwap(t2, b, a);
                            double t1New = recalcAvgAfterSwap(t1, c, b);
                            double newMax = Math.max(Math.max(t1New, t2New), t3New);
                            double newMin = Math.min(Math.min(t1New, t2New), t3New);
                            double newGap = newMax - newMin;
                            if (newGap < (Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill)).getAvgSkill()
                                    - Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill)).getAvgSkill())) {
                                // execute rotation
                                t3.removeMember(a);
                                t2.removeMember(b);
                                t1.removeMember(c);
                                t2.addMember(a);
                                t1.addMember(b);
                                t3.addMember(c);
                                applied = true;
                                noImproveCount = 0;
                            }
                        }
                    }
                }
            }

            if (!applied) {
                noImproveCount++;
            }

            if (noImproveCount >= NO_IMPROVE_LIMIT) {
                break;
            }
        }

        // final diagnostics
        Team finalMaxTeam = Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill));
        Team finalMinTeam = Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill));
        System.out.printf("Optimize finished after %d iterations. final gap=%.3f (max=%s %.3f, min=%s %.3f)%n",
                iter,
                finalMaxTeam.getAvgSkill() - finalMinTeam.getAvgSkill(),
                finalMaxTeam.getId(), finalMaxTeam.getAvgSkill(),
                finalMinTeam.getId(), finalMinTeam.getAvgSkill());

        return teams;
    }

    @Override
    public String saveTeamsToCSV(List<Team> teams, String filename) throws TeamFormationError {
        try {
            return teamCSVRepository.saveTeams(teams, filename);
        } catch (IOException e) {
            throw new TeamFormationError("Teams exporting to CSV failed", e);
        }
    }

    private double recalcAvgAfterSwap(Team team, Participant remove, Participant add) {
        double total = team.getAvgSkill() * team.getSize();
        total -= remove.getSkillLevel();
        total += add.getSkillLevel();
        return total / team.getSize();
    }
}
