package com.mosioj.entrainements.entities;

import com.google.gson.annotations.Expose;

import java.time.LocalDateTime;

public class SearchCriteria {

    @Expose
    private Integer minimalSize;

    @Expose
    private Integer maximalSize;

    @Expose
    private Integer fromMonthInclusive;

    @Expose
    private Integer toMonthInclusive;

    /** 1 = Monday, 2 = Tuesday, … 7 = Sunday (format applicatif) */
    @Expose
    private Integer dayOfWeek;

    private boolean onlyInMyFav;

    private User forUser;

    @Expose
    private Coach coach;

    private User savedBy;

    @Expose
    private LocalDateTime createdAt;

    private SearchCriteria() {
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public void setDayOfWeek(int dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public void setUser(User user) {
        this.savedBy = user;
    }

    public void setOnlyMyFav(boolean onlyInMyFav) {
        this.onlyInMyFav = onlyInMyFav;
    }

    public boolean getOnlInMyFav() {
        return onlyInMyFav;
    }

    public User getForUser() {
        return forUser;
    }

    public void setForUser(User forUser) {
        this.forUser = forUser;
    }

    public boolean shouldUseOrOperator() {
        return getFromMonthInclusive() > getToMonthInclusive();
    }

    public int getMinimalSize() {
        return minimalSize == null ? 0 : minimalSize;
    }

    public int getMaximalSize() {
        return maximalSize == null ? Integer.MAX_VALUE : maximalSize;
    }

    public int getFromMonthInclusive() {
        if (fromMonthInclusive == null) {
            return toMonthInclusive == null ? 1 : 13;
        }
        return fromMonthInclusive;
    }

    public int getToMonthInclusive() {
        if (toMonthInclusive == null) {
            return fromMonthInclusive == null ? 12 : -1;
        }
        return toMonthInclusive;
    }

    public Coach getCoach() {
        return coach;
    }

    /**
     * Valeur brute stockée (1 = Monday … 7 = Sunday). Peut être null.
     */
    public Integer getRawDayOfWeek() {
        return dayOfWeek;
    }

    /**
     * Format MySQL pour les requêtes TRAINING : 1 = Sunday, 2 = Monday, …
     */
    public Integer getDayOfWeek() {
        if (dayOfWeek != null) {
            if (dayOfWeek == 7) {
                return 1; // Sunday
            }
            return dayOfWeek + 1;
        }
        return null;
    }

    public static SearchCriteria build(Integer minimalSize,
                                       Integer maximalSize,
                                       Integer fromMonthInclusive,
                                       Integer toMonthInclusive) {
        SearchCriteria criteria = new SearchCriteria();
        criteria.minimalSize = minimalSize;
        criteria.maximalSize = maximalSize;
        criteria.fromMonthInclusive = fromMonthInclusive;
        criteria.toMonthInclusive = toMonthInclusive;
        return criteria;
    }

    @Override
    public String toString() {
        return "SearchCriteria{" +
                "minimalSize=" + minimalSize +
                ", maximalSize=" + maximalSize +
                ", fromMonthInclusive=" + fromMonthInclusive +
                ", toMonthInclusive=" + toMonthInclusive +
                ", dayOfWeek=" + dayOfWeek +
                ", coach=" + coach +
                ", forUser=" + forUser +
                ", onlyInSavedOnes=" + onlyInMyFav +
                '}';
    }

    public SearchCriteria merge(SearchCriteria newOne) {
        this.minimalSize = newOne.minimalSize;
        this.maximalSize = newOne.maximalSize;
        this.fromMonthInclusive = newOne.fromMonthInclusive;
        this.toMonthInclusive = newOne.toMonthInclusive;
        this.dayOfWeek = newOne.dayOfWeek;
        this.coach = newOne.coach;
        this.savedBy = newOne.savedBy;
        return this;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getSavedBy() {
        return savedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}