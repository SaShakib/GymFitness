package com.gym.gymfitness;

public class Exercise {
    private String id;
    private String name;
    private String gifUrl;
    private String bodyPart;

    public Exercise() {
    }
    public Exercise(String id, String name, String gifUrl, String bodyPart) {
        this.id = id;
        this.name = name;
        this.gifUrl = gifUrl;
        this.bodyPart = bodyPart;
    }

    // Getter and Setter methods
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGifUrl() {
        return gifUrl;
    }

    public void setGifUrl(String gifUrl) {
        this.gifUrl = gifUrl;
    }

    public String getBodyPart() {
        return bodyPart;
    }

    public void setBodyPart(String bodyPart) {
        this.bodyPart = bodyPart;
    }
}
