package pl.takuba.modules.local;

public interface LocalTool {
    String getName();
    String getDescription();

    String getInputLabel();
    String execute(String input);

}