# Практическое занятие № 1. Тема № 16

Учебный пример «Визуализатор алгоритмов сортировки». В каталоге KR1 находятся три исходных файла Java. Из корня репозитория выполните:

    javac --release 21 -d out KR1/Visualizer.java KR1/DemoInput.java KR1/Main.java
    java -cp out ru.sorting.Main quick 3 -1 3 0

Программа показывает кадры сортировки и выводит SORTED [-1, 0, 3, 3].
