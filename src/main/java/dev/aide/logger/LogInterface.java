package dev.aide.logger;

public interface LogInterface {
    Logger getLogger(String handle);
    Logger getLogger(Class<?> clazz);
    void set(LogLevelEnum lle, boolean b);
    void setColor(boolean b);
    boolean isEnable(LogLevelEnum lle);
    boolean isEnableColor();
}
