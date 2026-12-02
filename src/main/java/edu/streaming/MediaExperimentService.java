package edu.streaming;

import java.io.IOException;

public final class MediaExperimentService {
    private final InfraiClient infrai;
    public MediaExperimentService(InfraiClient infrai) { this.infrai = infrai; }

    public String assignLessonPlayer(String learnerId) throws IOException, InterruptedException {
        String userEnvelope = infrai.getUser(learnerId);
        String flagEnvelope = infrai.getFlagValue("lesson-player-ab", "control");
        String bucket = stableBucket(learnerId);
        String variant = bucket.equals("A") ? "control" : "treatment";
        return "learner=" + learnerId + ", variant=" + variant + ", userEnvelope=" + userEnvelope + ", flagEnvelope=" + flagEnvelope;
    }

    public static String stableBucket(String learnerId) {
        return (Math.floorMod(learnerId.hashCode(), 2) == 0) ? "A" : "B";
    }
}
