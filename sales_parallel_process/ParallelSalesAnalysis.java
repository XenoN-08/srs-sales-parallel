import java.io.File;
import java.util.*;

public class ParallelSalesAnalysis {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== СИСТЕМА ПАРАЛЛЕЛЬНОГО АНАЛИЗА ПРОДАЖ ===");

        // Определяем папку, из которой брать файлы (можно передать как аргумент)
        String folderPath = args.length > 0 ? args[0] : ".";
        File folder = new File(folderPath);

        // Ищем все CSV файлы
        File[] csvFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".csv"));

        if (csvFiles == null || csvFiles.length == 0) {
            System.err.println("❌ В папке " + folder.getAbsolutePath() + " не найдено CSV файлов.");
            return;
        }

        // Преобразуем в массив строк для обработки
        String[] filenames = Arrays.stream(csvFiles)
                .map(File::getAbsolutePath)
                .toArray(String[]::new);

        System.out.println("Найдено файлов для обработки: " + filenames.length);
        for (String file : filenames) {
            System.out.println(" - " + file);
        }

        long parallelTime = processParallel(filenames);
        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println("Параллельная обработка заняла: " + parallelTime + " мс");
    }

    public static long processParallel(String[] filenames) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        List<FileProcessor> processors = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (String filename : filenames) {
            FileProcessor processor = new FileProcessor(filename);
            processors.add(processor);
            Thread thread = new Thread(processor);
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        SalesStatistics stats = new SalesStatistics();
        for (FileProcessor processor : processors) {
            if (processor.getErrorMessage() != null) {
                System.err.println("Ошибка при обработке файла: " + processor.getErrorMessage());
            }
            processor.getResults().forEach(stats::addRecord);
        }

        stats.printReport();
        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }
}
