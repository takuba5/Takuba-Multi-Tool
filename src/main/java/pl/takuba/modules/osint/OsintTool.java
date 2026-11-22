package pl.takuba.modules.osint;

public interface OsintTool {
    String getName();
    String getDescription();

    String getInputLabel();
    String execute(String input);

}