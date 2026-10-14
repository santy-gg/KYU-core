package model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class EstrategiaDiscoverer {

	private final Class<EstrategiaDespacho> type = EstrategiaDespacho.class;

    public Set<EstrategiaDespacho> discover(String path) throws FileNotFoundException {
        File target = new File(path);
        if (!target.exists()) {
            throw new FileNotFoundException(path);
        }
        if (!target.isDirectory()) {
            throw new IllegalArgumentException(path);
        }

        URL[] cp;
        try {
            cp = new URL[] { target.toURI().toURL() };
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }

        try (URLClassLoader cl = new URLClassLoader(cp)) {
            return discover(target, cl);
        } catch (ClassNotFoundException e) {
            System.err.println("user.dir: " + System.getProperty("user.dir"));
            System.err.println("path: " + path);
            System.err.println("classpath: ");
            for (URL it : cp) {
                System.err.println(" - " + it);
            }
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Set<EstrategiaDespacho> discover(File target, ClassLoader cl) throws ClassNotFoundException {
        Comparator<EstrategiaDespacho> cmp = Comparator.comparing(t -> t.getClass().getName());
        Set<EstrategiaDespacho> result = new TreeSet<>(cmp);

        File[] files = target.listFiles();
        if (files == null) {
            return result;
        }

        for (File f : files) {
            if (!f.getName().endsWith(".class")) continue;
            Class<?> cls;
            try {
                cls = cl.loadClass(f.getName().replace(".class", ""));
            } catch (ClassNotFoundException e) {
                System.err.println("filename: " + f.getName());
                throw e;
            }

            if (!type.isAssignableFrom(cls)) continue;

            try {
                @SuppressWarnings("unchecked")
                EstrategiaDespacho instance = (EstrategiaDespacho) cls.getConstructor().newInstance();
                result.add(instance);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return result;
    }
}
