public class Sample {
    private String message;
    private int value;

    public Sample() {
        this.message = "Hello, ArkOBF!";
        this.value = 42;
    }

    public Sample(String message, int value) {
        this.message = message;
        this.value = value;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public int calculate(int x, int y) {
        return x + y * value;
    }

    public String process() {
        String result = "Processing: " + message;
        for (int i = 0; i < value; i++) {
            result += " " + i;
        }
        return result;
    }

    public static void main(String[] args) {
        Sample sample = new Sample();
        System.out.println(sample.getMessage());
        System.out.println(sample.getValue());
        System.out.println(sample.calculate(5, 3));
    }
}
