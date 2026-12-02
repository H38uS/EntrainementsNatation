package com.mosioj.entrainements.entities;

import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AuditTraining {

    private Long id;

    private Long trainingId;

    private Coach coach;

    private User createdBy;

    private String text;

    private Boolean requiresPull;

    private Boolean requiresPlaques;

    private Boolean requiresPalmes;

    private LocalDate dateSeance;

    /**
     * Size of the training, in meters
     */
    private int size;

    private Boolean isLongCourse;

    private Boolean isCourseSizeDefinedForSure;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private User updatedBy;

    private String modificationType;

    /**
     * Default constructor.
     */
    public AuditTraining() {
        // Used by Hibernate
    }

    /**
     * @param training The training.
     * @return The audit instance corresponding to the given training.
     */
    private static AuditTraining from(Training training) {
        AuditTraining auditTraining = new AuditTraining();
        auditTraining.trainingId = training.getId();
        auditTraining.coach = training.getCoach().orElse(null);
        auditTraining.createdBy = training.getCreatedBy();
        auditTraining.text = training.getText();
        auditTraining.requiresPull = training.doesRequirePull();
        auditTraining.requiresPlaques = training.doesRequirePlaques();
        auditTraining.requiresPalmes = training.doesRequirePalmes();
        auditTraining.dateSeance = training.getDateSeance();
        auditTraining.size = training.getSize();
        auditTraining.isLongCourse = training.isLongCourse();
        auditTraining.isCourseSizeDefinedForSure = training.isCourseSizeDefinedForSure();
        return auditTraining;
    }

    /**
     * Creates an audit instance after updating this training.
     *
     * @param training The training we want to modify.
     * @param user     The user that is about to modify this training.
     * @return The audit instance.
     */
    public static AuditTraining modifiedBy(Training training, User user) {
        AuditTraining auditTraining = from(training);
        auditTraining.updatedBy = user;
        auditTraining.modificationType = "UPDATE";
        return auditTraining;
    }

    /**
     * Creates an audit instance after deleting this training.
     *
     * @param training The training we want to delete.
     * @param user     The user that is about to delete this training.
     * @return The audit instance.
     */
    public static AuditTraining deletedBy(Training training, User user) {
        AuditTraining auditTraining = from(training);
        auditTraining.updatedBy = user;
        auditTraining.modificationType = "DELETE";
        return auditTraining;
    }

    /**
     * Creates an audit instance after creating this training.
     *
     * @param training The training we just created.
     * @param user     The user that created this training.
     * @return The audit instance.
     */
    public static AuditTraining createdBy(Training training, User user) {
        AuditTraining auditTraining = from(training);
        auditTraining.updatedBy = user;
        auditTraining.modificationType = "CREATE";
        return auditTraining;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AuditTraining training = (AuditTraining) o;
        return id.equals(training.id);
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setTrainingId(long trainingId) {
        this.trainingId = trainingId;
    }

    public void setText(String text) {
        this.text = text;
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

    public void setDateSeance(LocalDate dateSeance) {
        this.dateSeance = dateSeance;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public void setIsLongCourse(Boolean isLongCourse) {
        this.isLongCourse = isLongCourse;
    }

    public void setIsCourseSizeDefinedForSure(Boolean isCourseSizeDefinedForSure) {
        this.isCourseSizeDefinedForSure = isCourseSizeDefinedForSure;
    }

    public void setModificationType(String modificationType) {
        this.modificationType = modificationType;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public void setCreatedBy(User user) {
        this.createdBy = user;
    }

    public void setUpdatedBy(User user) {
        this.updatedBy = user;
    }

    public Long getId() {
        return id;
    }

    public Long getTrainingId() {
        return trainingId;
    }

    public Coach getCoach() {
        return coach;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public String getText() {
        return text;
    }

    public Boolean getRequiresPull() {
        return requiresPull;
    }

    public Boolean getRequiresPlaques() {
        return requiresPlaques;
    }

    public Boolean getRequiresPalmes() {
        return requiresPalmes;
    }

    public LocalDate getDateSeance() {
        return dateSeance;
    }

    public int getSize() {
        return size;
    }

    public Boolean getIsLongCourse() {
        return isLongCourse;
    }

    public Boolean getIsCourseSizeDefinedForSure() {
        return isCourseSizeDefinedForSure;
    }

    public User getUpdatedBy() {
        return updatedBy;
    }

    public String getModificationType() {
        return modificationType;
    }
}
