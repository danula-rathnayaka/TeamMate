package iit.edu.tms.service.result;

import iit.edu.tms.model.RemainderPolicy;

public class FormationOptionsResult {
    private boolean proceed = true;
    private boolean allowExtraLeaders = false;
    private boolean relaxGameCap = false;
    private RemainderPolicy remainderPolicy = RemainderPolicy.AUTO_DISTRIBUTE;

    // Getter for proceed flag
    public boolean isProceed() {
        return proceed;
    }

    // Setter for proceed flag
    public void setProceed(boolean proceed) {
        this.proceed = proceed;
    }

    // Getter for allowExtraLeaders flag
    public boolean isAllowExtraLeaders() {
        return allowExtraLeaders;
    }

    // Setter for allowExtraLeaders flag
    public void setAllowExtraLeaders(boolean allowExtraLeaders) {
        this.allowExtraLeaders = allowExtraLeaders;
    }

    // Getter for relaxGameCap flag
    public boolean isRelaxGameCap() {
        return relaxGameCap;
    }

    // Setter for relaxGameCap flag
    public void setRelaxGameCap(boolean relaxGameCap) {
        this.relaxGameCap = relaxGameCap;
    }

    // Getter for remainderPolicy
    public RemainderPolicy getRemainderPolicy() {
        return remainderPolicy;
    }

    // Setter for remainderPolicy
    public void setRemainderPolicy(RemainderPolicy remainderPolicy) {
        this.remainderPolicy = remainderPolicy;
    }
}
