package dsl;

import dsl.ast.Program;
import java_cup.runtime.Symbol;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java Main <input.test>");
            System.exit(1);
        }

        try {
            // Get input and output paths
            Path inputPath = Paths.get(args[0]);
            Path outputPath = Paths.get("GeneratedTests.java");

            // Create lexer and parser
            Lexer lexer = new Lexer(new FileReader(inputPath.toFile()));
            Parser parser = new Parser(lexer);

            // Parse input file
            Symbol parseResult = parser.parse();
            Program program = (Program) parseResult.value;

            // Generate code
            CodeGenerator generator = new CodeGenerator();
            String generatedCode = generator.generate(program);

            // Write output
            try (FileWriter writer = new FileWriter(outputPath.toFile())) {
                writer.write(generatedCode);
            }

            System.out.println("Successfully generated " + outputPath);

        } catch (IOException e) {
            System.err.println("Error reading/writing file: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error processing file: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}