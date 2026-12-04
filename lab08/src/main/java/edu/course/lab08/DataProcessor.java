package edu.course.lab08;

public class DataProcessor implements TaskFunction<double[], double[]> {
    @Override
    public double[] apply(double[] data) {
        if (data == null || data.length == 0) {
            throw new IllegalArgumentException("Набор данных не может быть пустым");
        }
        double sum = 0;
        for (double v : data) {
            sum += v;
        }
        return new double[]{sum, sum / data.length};
    }
}