import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.regex.Pattern;
import java.util.stream.Stream;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static String pathForSaveResult="";
    private static String prefixNameForFileResult="";
    private static boolean replaceDataInFileResult = false;
    private static boolean simpleStatistic = false;
    private static boolean fullStatistic = false;
    private static ArrayList<String> files = new ArrayList<>();

    private static final String[] options = new String[] { "-o","-p","-a","-s","-f" };

    private static ArrayList<String> data = new ArrayList<>();
    private static ArrayList<Long> dataLong = new ArrayList<>();
    private static ArrayList<Double> dataDouble = new ArrayList<>();
    private static ArrayList<String> dataString = new ArrayList<>();


    public static void main(String[] args) {
        if (args.length == 0) {
            PrintUsage();
            return;
        }

        for (String arg : args) {
            if (arg.equals("-h") || arg.equals("--help") || arg.equals("help")) {
                PrintUsage();
                return;
            }
        }

        boolean fOption = false;
        for (int i = 0; i < args.length; i++) {
            // обрабатываем опции в порядке появления
                if (fOption==true) {
                    fOption = false;
                    continue;
                }
                String opt = args[i];
                switch (opt) {
                    case "-o":
                        if (CheckOptionValue(args,i)&&CheckPath(args[i + 1])) {
                            pathForSaveResult= args[i+1];
                            fOption=true;
                            break;
                        }
                        else
                            PrintUsage();
                    case "-p":
                        if (CheckOptionValue(args,i)&&CheckFileName(args[i + 1])) {
                            prefixNameForFileResult = args[i + 1];
                            fOption=true;
                            break;
                        }
                        else
                            PrintUsage();
                    case "-a":
                        replaceDataInFileResult = true;
                        break;
                    case "-s":
                        simpleStatistic = true;
                        break;
                    case "-f":
                        fullStatistic= true;
                        break;
                    default:
                        files.add(args[i]);
                        break;
                }
        }
        if (files.size()==0) {
            System.out.println("Отсутсвует имя файла для чтения!");
            PrintUsage();
        }

        ReadFiles();
        PrepareData();
        PrintStatistic();
        WriteFiles(dataLong,"integers.txt");
        WriteFiles(dataDouble,"floats.txt");
        WriteFiles(dataString,"strings.txt");
        System.out.println("Программа закончила свою работу!");
    }

    private static boolean CheckPath(String path) {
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


    private static void PrepareData() {
        for (String l : data) {
            if (isLong(l) ) {
                dataLong.add(Long.parseLong(l));
            }
            else if (isDouble(l))
                dataDouble.add(Double.parseDouble(l));
            else
                dataString.add(l);
        }
    }

    private static void PrintStatistic() {
        if (simpleStatistic)
            System.out.println("Количество элементов в файлах: "+data.size());
        if (fullStatistic) {
            var longSum = dataLong.stream()
                    .mapToLong(l -> l)
                    .sum();
            System.out.println("Данные для целых чисел:\n" +
                    "минимальное - " + Collections.min(dataLong) + "\n" +
                    "максимальное - " + Collections.max(dataLong) + "\n" +
                    "сумма - " + longSum + "\n" +
                    "среднее - " + longSum/dataLong.size());
            var soubleSum = dataDouble.stream()
                    .mapToDouble(l -> l)
                    .sum();
            System.out.println("Данные для вещественных чисел:\n" +
                    "минимальное - " + Collections.min(dataDouble) + "\n" +
                    "максимальное - " + Collections.max(dataDouble) + "\n" +
                    "сумма - " + soubleSum + "\n" +
                    "среднее - " + soubleSum/dataDouble.size());
            System.out.println("Данные для строк:\n" +
                    "количество строк - " + dataString.size() + "\n" +
                    "длина самой короткой строки - " + dataString.stream()
                    .mapToInt(String::length).min().getAsInt() + "\n" +
                    "длина самой длинной строки  - " + dataString.stream()
                    .mapToInt(String::length).max().getAsInt());
        }

    }

    private static boolean isLong(String str) {
        try {
            Long.parseLong(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isDouble(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static <E> void WriteFiles(ArrayList<E> data,String fileEndForSave) {

        if (data.size()==0)
            return;
        String projectPath = System.getProperty("user.dir");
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

    private static void ReadFiles() {
        String projectPath = System.getProperty("user.dir");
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
    }

    private static boolean CheckOptionValue(String[] args, int i) {
        //проверяется что значение опции вообще существует (если последняя опция) и что оно не пустое
        try {
            for (String opt : options) {
                if (opt==args[i+1]) {
                    System.out.println("Пустое значение опции!");
                    return false;
                }
            }
        }
        catch (Exception e)
        {
            System.out.println("Ошибка! Некорректное значение опции!");
            PrintUsage();
            return false;
        }
        return true;
    }

    private static boolean CheckFileName(String name) {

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


    private static void PrintUsage() {
        System.out.println("Для запуска прогаммы используются следующие опции:\n" +
                "-o задает путь для сохранения результатов.Пример использования: C:\\result\\;\n" +
                "-p задает префикс имен выходных файлов;\n" +
                "-a задает режим добавления в существующие файлы результатов. По умолчанию файлы результатов перезаписываются;\n" +
                "-s использование краткой статистики. Краткая статистика содержит \n" +
                "       только количество элементов записанных в исходящие файлы;\n" +
                "-f полная статистика. Полная статистика для чисел\n" +
                "       дополнительно содержит минимальное и максимальное значения, сумма и среднее.\n" +
                "       Полная статистика для строк, помимо их количества, содержит также размер самой\n" +
                "       короткой строки и самой длинной");
        System.exit(0);
    }
}