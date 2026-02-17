package ru.vacancytracker.bot.model;

public class User {

    private final long chatId;
    private String timezone;

    private Integer regionIndex;
    private Integer minExperience;
    private Integer minSalary;

    private String keyword;

    private Integer notifyHour;
    private Integer notifyMinute;

    private boolean waitingForKeywordInput;
    private boolean waitingForNotifyInput;

    public User(long chatId, String timezone) {
        this.chatId = chatId;
        this.timezone = timezone;
    }

    public long getChatId() {
        return chatId;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public Integer getRegionIndex() {
        return regionIndex;
    }

    public void setRegionIndex(Integer regionIndex) {
        this.regionIndex = regionIndex;
    }

    public Integer getMinExperience() {
        return minExperience;
    }

    public void setMinExperience(Integer minExperience) {
        this.minExperience = minExperience;
    }

    public Integer getMinSalary() {
        return minSalary;
    }

    public void setMinSalary(Integer minSalary) {
        this.minSalary = minSalary;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getNotifyHour() {
        return notifyHour;
    }

    public Integer getNotifyMinute() {
        return notifyMinute;
    }

    public void setNotifyTime(Integer hour, Integer minute) {
        this.notifyHour = hour;
        this.notifyMinute = minute;
    }

    public boolean isWaitingForKeywordInput() {
        return waitingForKeywordInput;
    }

    public void setWaitingForKeywordInput(boolean waitingForKeywordInput) {
        this.waitingForKeywordInput = waitingForKeywordInput;
    }

    public boolean isWaitingForNotifyInput() {
        return waitingForNotifyInput;
    }

    public void setWaitingForNotifyInput(boolean waitingForNotifyInput) {
        this.waitingForNotifyInput = waitingForNotifyInput;
    }

    public boolean hasNotifyTime() {
        return notifyHour != null && notifyMinute != null;
    }

    public String notifyTimeLabel() {
        if (!hasNotifyTime()) return null;
        return String.format("%02d:%02d", notifyHour, notifyMinute);
    }

    public void clearNotifyTime() {
        this.notifyHour = null;
        this.notifyMinute = null;
    }
}





