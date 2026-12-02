package edu.streaming;

public final class MediaExperimentServiceTest {
    public static void main(String[] args) {
        require("A".equals(MediaExperimentService.stableBucket("learner-42")), "learner-42 stays in A");
        require(MediaExperimentService.stableBucket("learner-42").equals(MediaExperimentService.stableBucket("learner-42")), "same learner stays stable");
        System.out.println("stable bucket test passed");
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
