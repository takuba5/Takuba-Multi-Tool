package pl.takuba.modules.networking;

public interface NetworkingTool {
    String getName();
    String getDescription();

    String getInputLabel();
    String execute(String input);

}