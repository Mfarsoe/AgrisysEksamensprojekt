/* Henrik */
package exam.year.one;

import java.sql.Date;
public class VisitData {
    private final int location;
    private final long responder;
    private final Date visitDate;
    private final String duration;
    private final int feedAmount;
    private final int visitCount;

    // Privat konstruktør - bruges kun af builder
    private VisitData(Builder builder) {
        this.location = builder.location;
        this.responder = builder.responder;
        this.visitDate = builder.visitDate;
        this.duration = builder.duration;
        this.feedAmount = builder.feedAmount;
        this.visitCount = builder.visitCount;
    }


    // --- Builder-klasse ---
    public static class Builder {
        private int location;
        private long responder;
        private Date visitDate;
        private String duration;
        private int feedAmount;
        private int visitCount;

        public Builder location(int location) {
            this.location = location;
            return this;
        }
        public Builder responder(long responder) {
            this.responder = responder;
            return this;
        }
        public Builder visitDate(Date visitDate) {
            this.visitDate = visitDate;
            return this;
        }
        public Builder duration(String duration) {
            this.duration = duration;
            return this;
        }
        public Builder feedAmount(int feedAmount) {
            this.feedAmount = feedAmount;
            return this;
        }
        public Builder visitCount(int visitCount) {
            this.visitCount = visitCount;
            return this;
        }
        public VisitData build() {
            return new VisitData(this);
        }
    }

    // --- Getters ---
    public int getLocation() {
        return location;
    }
    public long getResponder() {
        return responder;
    }
    public Date getVisitDate() {
        return visitDate;
    }
    public String getDuration() {
        return duration;
    }
    public int getFeedAmount() {
        return feedAmount;
    }
    public int getVisitCount() {
        return visitCount;
    }
}
