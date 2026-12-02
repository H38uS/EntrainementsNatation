package com.mosioj.entrainements.entities;

import com.google.gson.annotations.Expose;
import com.mosioj.entrainements.utils.TextUtils;
import com.mosioj.entrainements.utils.date.DateUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class Training {

    @Expose
    private Long id;

    @Expose
    private Coach coach;

    @Expose
    private User createdBy;

    private String text;

    @Expose
    private String smileyText;

    @Expose
    private String htmlText;

    @Expose
    private Boolean requiresPull;

    @Expose
    private Boolean requiresPlaques;

    @Expose
    private Boolean requiresPalmes;

    @Expose
    private LocalDate dateSeance;

    @Expose
    private String dateSeanceString;

    @Expose
    private boolean isSavedByCurrentUser;

    /** Size of the training, in meters */
    @Expose
    private int size;

    @Expose
    private Boolean isLongCourse = false;

    @Expose
    private Boolean isCourseSizeDefinedForSure = false;

    private List<SavedTraining> savedByUsers;

    @Expose
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** Default constructor. */
    public Training() {
        // Used by Hibernate
    }

    public Training(String trainingText, LocalDate date) {
        text = trainingText == null ? "" : trainingText.trim();
        text = text.replace("’", "'").replace("–", "-");
        requiresPull = StringUtils.containsIgnoreCase(text, "pull");
        requiresPlaques = StringUtils.containsIgnoreCase(text, "plaq");
        requiresPalmes = StringUtils.containsIgnoreCase(text, "palm");
        postLoad();
        setDateSeance(date);
    }

    public void postLoad() {
        smileyText = TextUtils.transformCodeToSmiley(text);
        htmlText = TextUtils.interpreteMarkDown(TextUtils.prepareForMarkDown(smileyText));
    }

    public void setDateSeance(LocalDate dateSeance) {
        this.dateSeance = dateSeance;
        if (dateSeance != null) {
            dateSeanceString = dateSeance.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy")
                    .withLocale(Locale.FRENCH));
            dateSeanceString = dateSeanceString.substring(0, 1).toUpperCase() + dateSeanceString.substring(1);
        }
    }

    /**
     * @param createdBy the createdBy to set
     */
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * @return The training text as HTML.
     */
    public String getHtmlText() {
        return htmlText;
    }

    /**
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * @return the coach
     */
    public Optional<Coach> getCoach() {
        return Optional.ofNullable(coach);
    }

    /**
     * @param coach the coach to set
     */
    public Training withCoach(Coach coach) {
        this.coach = coach;
        return this;
    }

    /**
     * Flags this training as saved by the current user.
     */
    public void setSavedByCurrentUser() {
        isSavedByCurrentUser = true;
    }

    /**
     * @return the text
     */
    public String getText() {
        return text;
    }

    /**
     * @param text the text to set
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * @return La date de la séance.
     */
    public LocalDate getDateSeance() {
        return dateSeance;
    }

    /**
     * @return True if and only if the pull is required for this training.
     */
    public Boolean doesRequirePull() {
        return requiresPull;
    }

    /**
     * @return True if and only if the "palmes" are required for this training.
     */
    public Boolean doesRequirePalmes() {
        return requiresPalmes;
    }

    /**
     * @return True if and only if the "plaques" are required for this training.
     */
    public Boolean doesRequirePlaques() {
        return requiresPlaques;
    }

    /**
     * @return the size
     */
    public int getSize() {
        return size;
    }

    /**
     * @param size the size to set
     */
    public Training withSize(int size) {
        this.size = size;
        return this;
    }

    /**
     * @param isLongCourse the isLongCourse to set
     */
    public void setIsLongCourse(Boolean isLongCourse) {
        this.isLongCourse = isLongCourse;
        isCourseSizeDefinedForSure = true;
    }

    /**
     * @return Is it a 50m pool long training
     */
    public Boolean isLongCourse() {
        return isLongCourse;
    }

    /**
     * @return True if the size is known.
     */
    public Boolean isCourseSizeDefinedForSure() {
        return isCourseSizeDefinedForSure;
    }

    /**
     * Sets the created at attribute. Only usefull when duplicating the training.
     *
     * @param createdAt The previous create date time.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return The corresponding training.
     */
    public static Training with(String text, String date, int size) {
        return new Training(text, DateUtils.getAsDate(date).orElse(null)).withSize(size);
    }

    /**
     * @return The initial creator.
     */
    public User getCreatedBy() {
        return createdBy;
    }

    /**
     * @return The creation date.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Training training = (Training) o;
        return id.equals(training.id);
    }

    public void setRequiresPull(Boolean requiresPull) {
        this.requiresPull = requiresPull;
    }

    public void setRequiresPlaques(Boolean requiresPlaques) {
        this.requiresPlaques = requiresPlaques;
    }

    public void setRequiresPalmes(Boolean requiresPalmes) {
        this.requiresPalmes = requiresPalmes;
    }

    public void setIsCourseSizeDefinedForSure(Boolean isCourseSizeDefinedForSure) {
        this.isCourseSizeDefinedForSure = isCourseSizeDefinedForSure;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
