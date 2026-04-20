package com.arkobf.test;

public class SampleClass {
    private String message;
    private int count;

    public SampleClass() {
        this.message = "Hello, World!";
        this.count = 0;
    }

    public SampleClass(String message, int count) {
        this.message = message;
        this.count = count;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void increment() {
        count++;
    }

    public void decrement() {
        count--;
    }

    public String getFormattedMessage() {
        return message + " (count: " + count + ")";
    }

    public boolean isPositive() {
        return count > 0;
    }

    @Override
    public String toString() {
        return "SampleClass{message='" + message + "', count=" + count + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        SampleClass that = (SampleClass) obj;
        return count == that.count && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return 31 * count + message.hashCode();
    }
}
