public class Student {
    private String id;
    private String name;
    private String email;
    private String course;
    private String stream;
    private int marks;
    private String result;
    private int progress;

    public Student(String id, String name, String email, String course, String stream, int marks, String result, int progress) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.course = course;
        this.stream = stream;
        this.marks = marks;
        this.result = result;
        this.progress = progress;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public String getStream() { return stream; }
    public int getMarks() { return marks; }
    public String getResult() { return result; }
    public int getProgress() { return progress; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setCourse(String course) { this.course = course; }
    public void setStream(String stream) { this.stream = stream; }
    public void setMarks(int marks) { this.marks = marks; }
    public void setResult(String result) { this.result = result; }
    public void setProgress(int progress) { this.progress = progress; }

    // Simple manual JSON serialization
    public String toJson() {
        return "{\n" +
               "  \"id\": \"" + escapeJson(id) + "\",\n" +
               "  \"name\": \"" + escapeJson(name) + "\",\n" +
               "  \"email\": \"" + escapeJson(email) + "\",\n" +
               "  \"course\": \"" + escapeJson(course) + "\",\n" +
               "  \"stream\": \"" + escapeJson(stream) + "\",\n" +
               "  \"marks\": " + marks + ",\n" +
               "  \"result\": \"" + escapeJson(result) + "\",\n" +
               "  \"progress\": " + progress + "\n" +
               "}";
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
