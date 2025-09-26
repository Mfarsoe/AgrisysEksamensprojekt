/* Henrik */
package exam.year.one;

public class AnimalData {
    private final Long responder;
    private final int location;
    private final String sex;
    private final Double fcr;
    private final Integer responderCount;
    private final Double avgDailyGain;
    private final int count;

    // --- Privat konstruktør til Builder ---
    private AnimalData(Builder builder) {
        this.responder = builder.responder;
        this.location = builder.location;
        this.sex = builder.sex;
        this.fcr = builder.fcr;
        this.responderCount = builder.responderCount;
        this.avgDailyGain = builder.avgDailyGain;
        this.count = builder.count;
    }

    // --- Builder Klasse ---
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long responder;
        private int location;
        private String sex;
        private Double fcr;
        private Integer responderCount;
        private Double avgDailyGain;
        private int count;

        public Builder responder(Long responder) {
            this.responder = responder;
            return this;
        }

        public Builder location(int location) {
            this.location = location;
            return this;
        }

        public Builder sex(String sex) {
            this.sex = sex;
            return this;
        }

        public Builder fcr(Double fcr) {
            this.fcr = fcr;
            return this;
        }


        public Builder responderCount(Integer responderCount) {
            this.responderCount = responderCount;
            return this;
        }

        public Builder avgDailyGain(Double avgDailyGain) {
            this.avgDailyGain = avgDailyGain;
            return this;
        }
        public Builder count(int count) {
            this.count = count;
            return this;
        }

        public AnimalData build() {
            return new AnimalData(this);
        }
    }

    // --- Getters ---
    public Long getResponder() { return responder; }
    public int getLocation() { return location; }
    public String getSex() { return sex; }
    public Double getFcr() { return fcr; }
    public Integer getResponderCount() { return responderCount; }
    public Double getAvgDailyGain() { return avgDailyGain; }
    public int getCount() {
        return count;
    }
}

