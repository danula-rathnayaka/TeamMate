package iit.edu.tms.service.impl;

import iit.edu.tms.auth.OrganizerSession;
import iit.edu.tms.exception.TeamFormationException;
import iit.edu.tms.model.*;
import iit.edu.tms.repository.ParticipantRepository;
import iit.edu.tms.repository.TeamCSVRepository;
import iit.edu.tms.service.TeamService;
import iit.edu.tms.service.result.FormationOptionsResult;
import iit.edu.tms.service.result.TeamFormationResult;
import iit.edu.tms.service.result.TeamScoreResult;
import iit.edu.tms.service.result.ValidationResult;
import iit.edu.tms.service.task.BestTeamTask;
import iit.edu.tms.util.CLIInputHandler;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TeamServiceImpl implements TeamService {
    // Repository to access participant data
    private final ParticipantRepository participantRepository;

    // Repository to save team data to CSV
    private final TeamCSVRepository teamCSVRepository;

    // Constructor injection for repositories
    public TeamServiceImpl(ParticipantRepository participantRepository, TeamCSVRepository teamCSVRepository) {
        this.participantRepository = participantRepository;
        this.teamCSVRepository = teamCSVRepository;
    }

    @Override
    public TeamFormationResult formTeams(ValidationResult report, FormationOptionsResult opts, OrganizerSession session) throws TeamFormationException {
        // Ensure the organizer is authenticated before forming teams
        if (!session.isAuthenticated()) {
            throw new TeamFormationException("Organizer authentication required. Please log in first.");
        }

        // Compute the maximum number of participants from the same game allowed per team
        int maxSameGamePerTeam = this.computeGameCap(report.getTeamSize(), opts);

        // Form the initial teams with leaders and skill distribution
        TeamFormationResult initialTeamFormationResult = this.formInitialTeams(report.getTeamSize(), report, opts, maxSameGamePerTeam);

        // Optimize teams for skill balance across all teams
        return new TeamFormationResult(this.optimizeTeamSkillBalance(initialTeamFormationResult.teams(), maxSameGamePerTeam, 100, 1.5, 4), initialTeamFormationResult.remainderList());
    }

    @Override
    public ValidationResult validateDataset(int teamSize) throws TeamFormationException {
        ValidationResult report = new ValidationResult();

        // Retrieve all participants from the repository
        // SQ ITF 2.1.1
        List<Participant> participants = participantRepository.getAllParticipants();
        if (participants.isEmpty())
            throw new TeamFormationException("No participants found. Please import or register participants before forming teams.");

        // Store initial records of the report
        report.setTotal(participants.size());
        report.setNumTeams(Math.max(1, participants.size() / teamSize));
        report.setTeamSize(teamSize);
        report.setParticipants(participants);

        // Maps to count occurrences of each enum type
        Map<PersonalityType, Long> personalityCount = new EnumMap<>(PersonalityType.class);
        Map<RoleType, Long> roleCount = new EnumMap<>(RoleType.class);
        Map<String, Long> gameCount = new HashMap<>();

        // Count occurrences for each participant
        for (Participant p : participants) {
            // Count personality type
            personalityCount.merge(p.getPersonalityType(), 1L, Long::sum);

            // Count role
            roleCount.merge(p.getRole(), 1L, Long::sum);

            // Count game
            gameCount.merge(p.getGame(), 1L, Long::sum);
        }

        // Ensure all enum values are represented, even if count = 0
        for (PersonalityType pt : PersonalityType.values()) {
            personalityCount.putIfAbsent(pt, 0L);
        }
        for (RoleType rt : RoleType.values()) {
            roleCount.putIfAbsent(rt, 0L);
        }

        // Store detailed counts in the report
        report.setLeaders(personalityCount.getOrDefault(PersonalityType.LEADER, 0L));
        report.setThinkers(personalityCount.getOrDefault(PersonalityType.THINKER, 0L));
        report.setBalanced(personalityCount.getOrDefault(PersonalityType.BALANCED, 0L));
        report.setObservers(personalityCount.getOrDefault(PersonalityType.OBSERVER, 0L));

        // Include role and game distributions
        report.setRoleCounts(roleCount);
        report.setGameCounts(gameCount);

        // Calculate how many participants are left over after forming full teams
        report.setLeftover(report.getTotal() - (report.getNumTeams() * report.getTeamSize()));

        // Return the completed validation report
        return report;
    }

    @Override
    public FormationOptionsResult askUserForFormationOptions(ValidationResult report) {
        FormationOptionsResult opts = new FormationOptionsResult();
        List<String> warnings = report.getWarnings();

        // No warnings: proceed with default constraints
        if (warnings.isEmpty()) {
            System.out.println("\nValidation Success. Proceeding with default constraints.");
            return opts;
        }

        // Display validation warnings to the user
        System.out.println("\n\nValidation Warnings:");
        for (int i = 0; i < warnings.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + warnings.get(i));
        }

        // Handle leader shortages or surplus
        if (report.getLeaders() < report.getNumTeams()) {
            System.out.println("\nNot enough Leaders (" + report.getLeaders() + " < " + report.getNumTeams() + "). How do you want to proceed?");
            System.out.println("[1] Allow some teams to have NO leader");
            System.out.println("[2] Abort and fix data");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
            if ("2".equals(choice)) {
                opts.setProceed(false);
                return opts;
            }
        } else if (report.getLeaders() > report.getNumTeams()) {
            System.out.println("\nMore Leaders (" + report.getLeaders() + ") than teams (" + report.getNumTeams() + "). How to handle extra leaders?");
            System.out.println("[1] Allow up to many leaders per team");
            System.out.println("[2] Abort and update dataset");
            String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
            if ("2".equals(choice)) {
                opts.setProceed(false);
                return opts;
            }
            opts.setAllowExtraLeaders(true);
        }

        // Handle role shortages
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

        // Handle high concentration of participants from the same game
        if (report.getGameCounts() != null && !report.getGameCounts().isEmpty()) {
            long maxFreq = report.getGameCounts().values().stream().mapToLong(Long::longValue).max().orElse(0L);
            int defaultCap = (int) Math.ceil(report.getTeamSize() * 0.5);

            if (maxFreq > (long) report.getNumTeams() * defaultCap) {
                System.out.println("\nHigh concentration detected in one game (" + maxFreq + " players).");
                System.out.println("This exceeds the default capacity (" + defaultCap + " per team).");
                System.out.println("[1] Enforce strict game cap (" + defaultCap + " per team)");
                System.out.println("[2] Relax game cap (allow up to " + report.getTeamSize() + " per team)");
                String choice = CLIInputHandler.getValidatedInput("Enter 1/2: ", s -> s.equals("1") || s.equals("2"), "Invalid choice. Enter 1 or 2.");
                opts.setRelaxGameCap("2".equals(choice));
            }
        }

        // Handle leftover participants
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

        return opts;
    }

    @Override
    public String saveTeamsToCSV(List<Team> teams, List<Participant> unassigned, String filename) throws TeamFormationException {
        try {
            // Delegate CSV saving to the repository
            return teamCSVRepository.saveTeams(teams, unassigned, filename);
        } catch (IOException e) {
            throw new TeamFormationException("Failed to export teams to CSV file.", e);
        }
    }

    // Forms initial teams using leader placement and skill-based distribution.
    private TeamFormationResult formInitialTeams(Integer teamSize, ValidationResult report, FormationOptionsResult opts, int maxSameGamePerTeam) throws TeamFormationException {
        if (report.getParticipants().isEmpty())
            throw new TeamFormationException("No participants found. Please import or register participants before forming teams.");
        if (teamSize == null || teamSize <= 0) throw new TeamFormationException("Team size must be greater than 0.");

        // Create empty teams
        List<Team> teams = IntStream.range(1, report.getNumTeams() + 1).mapToObj(i -> new Team("Team-%d".formatted(i))).toList();

        // Group participants by personality type
        Map<PersonalityType, List<Participant>> byPersonality = groupByPersonality(report.getParticipants());

        // Extract leaders and sort by skill descending
        List<Participant> leaders = new ArrayList<>(byPersonality.getOrDefault(PersonalityType.LEADER, Collections.emptyList()));
        leaders.sort(Comparator.comparingInt(Participant::getSkillLevel).reversed());

        // Place leaders in teams
        placeLeaders(leaders, teams, maxSameGamePerTeam, opts.isAllowExtraLeaders());

        // Categorize remaining participants by skill tiers
        Map<String, List<Participant>> tiers = categorizeBySkill(byPersonality.entrySet().stream().filter(entry -> entry.getKey() != PersonalityType.LEADER).flatMap(entry -> entry.getValue().stream()).toList());

        // Interleave participants from high/mid/low tiers for balanced assignment
        LinkedList<Participant> fillQueue = interleaveTiers(tiers.get("high"), tiers.get("mid"), tiers.get("low"));

        // Priority queue to always assign to team with smallest skill impact
        PriorityQueue<Team> heap = new PriorityQueue<>();
        heap.addAll(teams);

        ExecutorService pool = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
        List<Participant> remainderList = new ArrayList<>();

        // Assign participants to best team using parallel evaluation
        while (!fillQueue.isEmpty()) {
            Participant p = fillQueue.poll();
            double globalAvgSkill = report.getParticipants().stream().mapToDouble(Participant::getSkillLevel).average().orElse(0.0);
            Team best = findBestTeamParallel(pool, new ArrayList<>(heap), p, teamSize, maxSameGamePerTeam, globalAvgSkill);
            if (best != null) {
                best.addMember(p);
                heap.remove(best);
                heap.offer(best);
            } else {
                remainderList.add(p);
            }
        }

        // Handle leftover participants based on user-selected remainder policy
        if (opts.getRemainderPolicy() == RemainderPolicy.AUTO_DISTRIBUTE) {
            for (Participant p : new ArrayList<>(remainderList)) {
                Team t = teams.stream().filter(team -> canAddByGameCapRelaxed(team, p, maxSameGamePerTeam, opts.isRelaxGameCap())).min(Comparator.comparingInt(Team::getSize)).orElse(null);
                if (t != null) {
                    t.addMember(p);
                    remainderList.remove(p);
                }
            }
        } else if (opts.getRemainderPolicy() == RemainderPolicy.PROMPT_PER_ITEM) {
            handleRemainderParticipants(remainderList, teams, maxSameGamePerTeam, opts);
        }

        pool.shutdownNow();

        return new TeamFormationResult(teams, remainderList);
    }

    // Computes the default or relaxed maximum number of participants from the same game allowed per team.
    private int computeGameCap(int teamSize, FormationOptionsResult opts) {
        int defaultCap = (int) Math.ceil(teamSize * 0.5);

        if (opts.isRelaxGameCap()) {
            return teamSize;
        }

        return defaultCap;
    }

    // Groups participants by their personality type.
    private Map<PersonalityType, List<Participant>> groupByPersonality(List<Participant> participants) {
        Map<PersonalityType, List<Participant>> grouped = participants.stream().collect(Collectors.groupingBy(Participant::getPersonalityType));
        grouped.replaceAll((type, list) -> list.stream().sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed()).toList());
        return grouped;
    }

    // Categorizes participants into skill tiers: high, mid, low.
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

    // Checks if a participant can be added to a team respecting game cap constraint.
    private boolean canAddByGameCap(Team t, Participant p, int maxSameGamePerTeam) {
        long sameGameCount = t.getMembers().stream().filter(m -> m.getGame().equals(p.getGame())).count();
        return sameGameCount < maxSameGamePerTeam;
    }

    // Interleaves participants from high, mid, low tiers for balanced assignment.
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

    // Places leaders into teams ensuring constraints are followed.
    private Set<String> placeLeaders(List<Participant> leaders, List<Team> teams, int maxSameGamePerTeam, boolean isAllowExtraLeaders) {
        int maxLeadersPerTeam = isAllowExtraLeaders ? (int) Math.ceil((double) leaders.size() / teams.size()) : 1;
        Set<String> alreadyPlacedIds = new HashSet<>();

        // Shuffle leaders so assignment is randomized but fair
        Collections.shuffle(leaders, new Random());

        int numLeaders = leaders.size();

        // Distribute one leader per team
        int leadersPlaced = 0;
        for (int i = 0; i < Math.min(teams.size(), numLeaders); i++) {
            Team team = teams.get(i);
            Participant leader = leaders.get(i);

            if (canAddByGameCap(team, leader, maxSameGamePerTeam)) {
                team.addMember(leader);
                alreadyPlacedIds.add(leader.getId());
                leadersPlaced++;
            }
        }

        // Handle leftover leaders
        List<Participant> leftovers = leaders.subList(leadersPlaced, numLeaders);

        if (leftovers.isEmpty()) {
            return alreadyPlacedIds;
        }

        for (Participant leader : leftovers) {
            // Find a team that can still take another leader (under maxLeadersPerTeam)
            Optional<Team> available = teams.stream().filter(t -> t.getLeaderCount() < maxLeadersPerTeam).filter(t -> canAddByGameCap(t, leader, maxSameGamePerTeam)).findFirst();

            if (available.isPresent()) {
                Team t = available.get();
                t.addMember(leader);
                alreadyPlacedIds.add(leader.getId());
            } else {
                // If no valid team, try the smallest team fallback
                Team fallback = teams.stream().min(Comparator.comparingInt(Team::getSize)).orElse(teams.getFirst());
                if (canAddByGameCap(fallback, leader, maxSameGamePerTeam)) {
                    fallback.addMember(leader);
                    alreadyPlacedIds.add(leader.getId());
                }
            }
        }
        return alreadyPlacedIds;
    }

    // Finding the best team to place a participant parallel using threads
    private Team findBestTeamParallel(ExecutorService pool, List<Team> teamsSnapshot, Participant p, int teamSize, int maxSameGamePerTeam, double globalAvgSkill) throws TeamFormationException {

        // Best Team Task for the participant for all the teams
        List<Callable<TeamScoreResult>> tasks = new ArrayList<>();
        for (Team team : teamsSnapshot) {
            tasks.add(new BestTeamTask(team, p, teamSize, maxSameGamePerTeam, globalAvgSkill));
        }

        try {
            // Invoke the threads
            List<Future<TeamScoreResult>> futures = pool.invokeAll(tasks);
            TeamScoreResult best = null;

            // Get the outputs and return the best team
            for (Future<TeamScoreResult> f : futures) {
                TeamScoreResult st = f.get();
                if (st.score() <= Double.NEGATIVE_INFINITY / 2) continue;
                if (best == null || st.score() > best.score()) best = st;
            }

            return best == null ? null : best.team();

        } catch (InterruptedException ie) {
            // Handle thread interruption during parallel computation
            Thread.currentThread().interrupt();
            throw new TeamFormationException(String.format("Thread interrupted while computing best team for participant '%s'. Team assignment aborted.", p.getName()), ie);
        } catch (ExecutionException ee) {
            // Handle exceptions thrown by tasks executed in parallel
            Throwable cause = ee.getCause();
            String causeMsg = (cause != null && cause.getMessage() != null) ? cause.getMessage() : "Unknown internal error";
            throw new TeamFormationException(String.format("An error occurred while evaluating team scores in parallel for participant '%s'. Possible cause: %s", p.getName(), causeMsg), ee);
        } catch (Exception e) {
            // Handle any other unexpected errors during team formation
            throw new TeamFormationException(String.format("Unexpected error during team formation for participant '%s' across %d teams.", p.getName(), teamsSnapshot.size()), e);
        }
    }

    // Checks if a participant can be added to a team, considering relaxed game cap if enabled.
    private boolean canAddByGameCapRelaxed(Team t, Participant p, int maxSameGamePerTeam, boolean relax) {
        long sameGameCount = t.getMembers().stream().filter(m -> m.getGame().equals(p.getGame())).count();
        return sameGameCount < maxSameGamePerTeam;
    }

    private void handleRemainderParticipants(List<Participant> remainderList, List<Team> teams, int maxSameGamePerTeam, FormationOptionsResult opts) {
        // Display header for manual assignment of leftover participants
        System.out.println("\n=== Manual Remainder Assignment ===");
        System.out.println("You chose to review leftover participants one by one.\n");

        // Iterate over leftover participants for manual assignment
        for (Iterator<Participant> it = remainderList.iterator(); it.hasNext(); ) {
            Participant p = it.next();

            // Print participant details
            System.out.println("\n--------------------------------------------");
            System.out.println("Leftover Participant Details:");
            System.out.println("  Name:  " + p.getName());
            System.out.println("  Skill: " + p.getSkillLevel());
            System.out.println("  Role:  " + p.getRole());
            System.out.println("  Game:  " + p.getGame());
            System.out.println("--------------------------------------------");

            // Display assignment options
            System.out.println("Options:");
            System.out.println("[1] Add to the smallest team");
            System.out.println("[2] Skip (keep unassigned for manual handling)");

            // Get validated user input
            String choice = CLIInputHandler.getValidatedInput("Enter choice (1/2): ", s -> s.equals("1") || s.equals("2"), "Invalid input. Please enter 1 or 2.");

            if ("1".equals(choice)) {
                // Find the team with the smallest size
                Team target = teams.stream().min(Comparator.comparingInt(Team::getSize)).orElse(null);

                // Attempt to add participant to team respecting game cap constraints
                if (target != null && canAddByGameCapRelaxed(target, p, maxSameGamePerTeam, opts.isRelaxGameCap())) {
                    target.addMember(p);
                    System.out.println("Successfully added " + p.getName() + " to " + target.getId());
                    it.remove(); // Remove from remainder list once assigned
                } else {
                    System.out.println("Could not assign " + p.getName() + " due to game cap or team constraints.");
                }
            } else {
                // Skip this participant
                System.out.println("Skipped " + p.getName() + " (left unassigned).");
            }
        }

        // Print summary of remaining unassigned participants
        if (remainderList.isEmpty()) {
            System.out.println("\nAll leftover participants have been successfully distributed.");
        } else {
            System.out.println("\nRemaining unassigned participants: " + remainderList.size());
        }
    }

    private List<Team> optimizeTeamSkillBalance(List<Team> teams, int maxSameGamePerTeam, int maxIter, double targetGap, int K) {
        // Validate input: at least two teams required
        if (teams == null || teams.size() < 2) return teams;
        if (K < 1) K = 3;
        final int NO_IMPROVE_LIMIT = 5;

        int iter = 0;
        int noImproveCount = 0;

        // Iteratively attempt to balance team skills
        while (iter < maxIter) {
            iter++;

            // Iteratively attempt to balance team skills
            Team strongest = Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill));
            Team weakest = Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill));
            double maxAvg = strongest.getAvgSkill();
            double minAvg = weakest.getAvgSkill();
            double gap = maxAvg - minAvg;

            // Stop if skill gap is within acceptable range
            if (gap <= targetGap) {
                break;
            }

            boolean applied = false;

            // Greedy candidate pair (non-leaders preferred)
            Participant strongCandidate = strongest.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER).min(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);

            Participant weakCandidate = weakest.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER).max(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);

            if (strongCandidate != null && weakCandidate != null) {
                // Check if swap respects game cap
                boolean strongOk = strongest.getMembers().stream().filter(m -> m.getGame().equals(weakCandidate.getGame())).count() <= maxSameGamePerTeam;
                boolean weakOk = weakest.getMembers().stream().filter(m -> m.getGame().equals(strongCandidate.getGame())).count() <= maxSameGamePerTeam;

                // Perform swap if it reduces skill gap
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

            // If greedy fails, try bounded exhaustive search within top-K/bottom-K candidates
            if (!applied) {
                // collect candidate lists (prefer non-leaders)
                List<Participant> strongCandidates = strongest.getMembers().stream().sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed()) // highest first (we want high -> move out)
                        .filter(m -> m.getPersonalityType() != PersonalityType.LEADER).limit(K).toList();

                List<Participant> weakCandidates = weakest.getMembers().stream().sorted(Comparator.comparingInt(Participant::getSkillLevel)) // lowest first (we want low -> move out)
                        .filter(m -> m.getPersonalityType() != PersonalityType.LEADER).limit(K).toList();

                // fallback if either empty, include leaders as last resort
                if (strongCandidates.isEmpty())
                    strongCandidates = strongest.getMembers().stream().sorted(Comparator.comparingInt(Participant::getSkillLevel).reversed()).limit(K).toList();
                if (weakCandidates.isEmpty())
                    weakCandidates = weakest.getMembers().stream().sorted(Comparator.comparingInt(Participant::getSkillLevel)).limit(K).toList();

                double bestImprovement = 0.0;
                Participant bestFromStrong = null;
                Participant bestFromWeak = null;
                double bestNewGap = gap;

                // Evaluate all candidate pairs
                for (Participant sCand : strongCandidates) {
                    for (Participant wCand : weakCandidates) {
                        // skip same person
                        if (sCand.getId().equals(wCand.getId())) continue;

                        // quick hard constraints
                        long strongSameGame = strongest.getMembers().stream().filter(m -> m.getGame().equals(wCand.getGame())).count();
                        long weakSameGame = weakest.getMembers().stream().filter(m -> m.getGame().equals(sCand.getGame())).count();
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

                // Apply best found swap if it improves balance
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

            // 3-way rotation fallback (cheap attempt)
            if (!applied) {
                // pick next worst/next best teams
                List<Team> sortedByAvg = new ArrayList<>(teams);
                sortedByAvg.sort(Comparator.comparingDouble(Team::getAvgSkill));
                if (sortedByAvg.size() >= 3) {
                    Team t1 = sortedByAvg.get(0);  // weakest
                    Team t2 = sortedByAvg.get(sortedByAvg.size() / 2); // mid
                    Team t3 = sortedByAvg.get(sortedByAvg.size() - 1);  // strongest

                    // pick simple rotation candidates (non-leaders preferred)
                    Participant a = t3.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER).min(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);
                    Participant b = t2.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER).min(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);
                    Participant c = t1.getMembers().stream().filter(m -> m.getPersonalityType() != PersonalityType.LEADER).max(Comparator.comparingInt(Participant::getSkillLevel)).orElse(null);

                    // Validate rotation feasibility
                    if (a != null && b != null && c != null) {
                        // simulate rotation t3(a)->t2, t2(b)->t1, t1(c)->t3 and ensure game caps OK
                        boolean ok1 = t2.getMembers().stream().filter(m -> m.getGame().equals(a.getGame())).count() <= maxSameGamePerTeam;
                        boolean ok2 = t1.getMembers().stream().filter(m -> m.getGame().equals(b.getGame())).count() <= maxSameGamePerTeam;
                        boolean ok3 = t3.getMembers().stream().filter(m -> m.getGame().equals(c.getGame())).count() <= maxSameGamePerTeam;
                        if (ok1 && ok2 && ok3) {
                            // compute new extremes roughly (cheap check using recalcAvgAfterSwap)
                            double t3New = recalcAvgAfterSwap(t3, a, c);
                            double t2New = recalcAvgAfterSwap(t2, b, a);
                            double t1New = recalcAvgAfterSwap(t1, c, b);
                            double newMax = Math.max(Math.max(t1New, t2New), t3New);
                            double newMin = Math.min(Math.min(t1New, t2New), t3New);
                            double newGap = newMax - newMin;
                            if (newGap < (Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill)).getAvgSkill() - Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill)).getAvgSkill())) {
                                // Execute rotation to improve balance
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

            // Increment no-improvement counter if no swap or rotation applied
            if (!applied) {
                noImproveCount++;
            }

            // Stop early if no improvement for consecutive iterations
            if (noImproveCount >= NO_IMPROVE_LIMIT) {
                break;
            }
        }

        // final diagnostics
        Team finalMaxTeam = Collections.max(teams, Comparator.comparingDouble(Team::getAvgSkill));
        Team finalMinTeam = Collections.min(teams, Comparator.comparingDouble(Team::getAvgSkill));

        // Final diagnostics: print skill gap and team stats
        System.out.printf("\nFormed Teams Skill Gap = %.3f%n", finalMaxTeam.getAvgSkill() - finalMinTeam.getAvgSkill());
        System.out.printf("Max Team = %s (%.3f)%n", finalMaxTeam.getId(), finalMaxTeam.getAvgSkill());
        System.out.printf("Min Team = %s (%.3f)%n", finalMinTeam.getId(), finalMinTeam.getAvgSkill());

        return teams;
    }

    private double recalcAvgAfterSwap(Team team, Participant remove, Participant add) {
        // Compute new team average skill after swapping participants
        double total = team.getAvgSkill() * team.getSize();
        total -= remove.getSkillLevel();
        total += add.getSkillLevel();
        return total / team.getSize();
    }
}
