import java.io.PrintStream;

public interface Cli {
    String getHelloMessage();
    void execute(CommandLineParser commandLine, PrintStream output);
    boolean finished();
}
