import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class FileController {
    private static String projectPath = System.getProperty("user.dir");

    public static ArrayList<String> ReadFiles(ArrayList<String> files) {
        ArrayList<String> data = new ArrayList<>();
        for (String f : files) {
            BufferedReader reader;
            try {
                reader = new BufferedReader(new FileReader(projectPath+"/src/"+f));
                String line = reader.readLine();
                while (line != null) {
                    data.add(line);
                    line = reader.readLine();
                }
                reader.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return data;
    }

    public static <E> void WriteFiles(ArrayList<E> data, String fileEndForSave,
     String pathForSaveResult, String prefixNameForFileResult, boolean replaceDataInFileResult) {

        if (data.size()==0)
            return;
        Path path;
        Path directory;

        try {
            if(pathForSaveResult.toString()=="")
                path = Paths.get(projectPath,prefixNameForFileResult+fileEndForSave);
            else {
                path = Paths.get(pathForSaveResult, prefixNameForFileResult + fileEndForSave);
                directory = Files.createDirectory(path);
            }
        } catch (Exception e) {
            System.out.println("Ошибка создания пути к файлу! "+e.getMessage()+" Возможно отсутствуют необходимые права или задан не корретный путь!");
            return;
        }

        StandardOpenOption optCr = StandardOpenOption.CREATE;
        if (replaceDataInFileResult&&Files.exists(path))
            optCr = StandardOpenOption.APPEND;

        path.normalize();
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8, optCr)) {
            for (var line : data) {
                bw.write(line.toString());
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Ошибка сохранения файла! "+e.getMessage()+" Возможно задан не корретный путь!");
            return;
        }
    }

    public static boolean CheckPath(String path) {
        if (path == null || path.isEmpty()) {
            System.out.println("Ошибка! пустой путь!");
            return false;
        }

        //вообще то это не все символы которые нельзя и плюс еще зависит от ОС и ее версии
        if (path.matches(".*[*?<>|].*")) {
            System.out.println("Ошибка! недопустимый символ в пути!");
            return false;
        }

        if (path.trim().isEmpty()) {
            System.out.println("Ошибка! Путь не может состоять только из пробелов!");
            return false;
        }

        if (path.length()>=50){
            System.out.println("Ошибка! Путь не может быть длиннее 50 символов!");
            return false;
        }

        try {
            Path testPath = Paths.get(path);
            //достаточно много нюансов в пути пропускается!!!!
        } catch (Exception e) {
            System.out.println("Ошибка создания пути к файлу!");
            return false;
        }

        return true;
    }

    public static boolean CheckFileName(String name) {

        if (name == null || name.isEmpty()) {
            System.out.println("Ошибка! пустое имя файла!");
            return false;
        }

        //вообще то это не все символы которые нельзя и плюс еще зависит от ОС и ее версии
        if (name.matches(".*[\\\\/:*?\"<>|].*")) {
            System.out.println("Ошибка! недопустимый символ в имени файла!");
            return false;
        }

        if (name.trim().isEmpty()) {
            System.out.println("Ошибка! Имя файла не может состоять только из пробелов!");
            return false;
        }

        if (name.length()>=30){
            System.out.println("Ошибка! Имя файла не может быть длиннее 30 символов!");
            return false;
        }

        return true;
    }



}
