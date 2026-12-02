package edu.streaming;

public final class MediaLessonExample {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || args[0].isBlank()) {
            throw new IllegalArgumentException("Usage: MediaLessonExample <existing-auth-user-id>");
        }
        String key = System.getenv("INFRAI_API_KEY");
        if (key == null || key.isBlank()) throw new IllegalStateException("Set INFRAI_API_KEY first");
        String learnerId = args[0];
        MediaExperimentService service = new MediaExperimentService(new InfraiClient(key));
        System.out.println(service.assignLessonPlayer(learnerId));
    }
}
