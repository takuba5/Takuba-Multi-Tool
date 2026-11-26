package pl.takuba.modules.utilities;

public interface UtilitiesTool {

    String getName();
    String getDescription();

    String getInputLabel();
    String execute(String input);

}