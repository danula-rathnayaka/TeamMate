package iit.edu.tms.service.result;

import iit.edu.tms.model.RemainderPolicy;

public class FormationOptions {
    private boolean proceed = true;
    private boolean allowExtraLeaders = false;
    private boolean allowTeamsWithoutLeader = true;
    private boolean relaxGameCap = false;
    private RemainderPolicy remainderPolicy = RemainderPolicy.AUTO_DISTRIBUTE;

    // Getters and Setters for each field

    public boolean isProceed() {
        return proceed;
    }

    public void setProceed(boolean proceed) {
        this.proceed = proceed;
    }

    public boolean isAllowExtraLeaders() {
        return allowExtraLeaders;
    }

    public void setAllowExtraLeaders(boolean allowExtraLeaders) {
        this.allowExtraLeaders = allowExtraLeaders;
    }

    public boolean isAllowTeamsWithoutLeader() {
        return allowTeamsWithoutLeader;
    }

    public void setAllowTeamsWithoutLeader(boolean allowTeamsWithoutLeader) {
        this.allowTeamsWithoutLeader = allowTeamsWithoutLeader;
    }

    public boolean isRelaxGameCap() {
        return relaxGameCap;
    }

    public void setRelaxGameCap(boolean relaxGameCap) {
        this.relaxGameCap = relaxGameCap;
    }

    public RemainderPolicy getRemainderPolicy() {
        return remainderPolicy;
    }

    public void setRemainderPolicy(RemainderPolicy remainderPolicy) {
        this.remainderPolicy = remainderPolicy;
    }
}
