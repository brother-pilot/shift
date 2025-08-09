import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static Path pathForSaveResult;
    private static String prefixNameForFileResult;
    private static boolean replaceDataInFileResult = false;
    private static boolean simpleStatistic = false;
    private static boolean fullStatistic = false;
    private static ArrayList<String> files = new ArrayList<>();

    private static final String[] options = new String[] { "-o","-p","-a","-s","-f" };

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
                        if (CheckOptionValue(args,i)&&CheckFileName(args[i + 1])) {
                            pathForSaveResult= Paths.get(args[i+1]);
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
        int u=0;
        System.out.println("окончание программы!");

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