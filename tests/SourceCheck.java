import com.sun.source.util.JavacTask;
import javax.tools.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/** Parse every Java source using the actual JDK compiler. Does not resolve Android SDK symbols. */
public final class SourceCheck {
    public static void main(String[] args) throws Exception {
        JavaCompiler c=ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> d=new DiagnosticCollector<>();
        try(StandardJavaFileManager fm=c.getStandardFileManager(d,Locale.ROOT,null);
            java.util.stream.Stream<Path> walk=Files.walk(Paths.get(args[0]))) {
            List<File> files=walk.filter(p->p.toString().endsWith(".java")).map(Path::toFile).collect(Collectors.toList());
            JavacTask task=(JavacTask)c.getTask(null,fm,d,Arrays.asList("-proc:none","-source","8","-Xlint:-options"),null,fm.getJavaFileObjectsFromFiles(files));
            task.parse();
            for(Diagnostic<?> dia:d.getDiagnostics())if(dia.getKind()==Diagnostic.Kind.ERROR){System.err.println(dia);System.exit(1);}
            System.out.println("PASS: Java syntax parsed ("+files.size()+" Android source files)");
        }
    }
}
