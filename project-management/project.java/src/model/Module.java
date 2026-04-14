package model;

public class Module {

    private int id;
    private String moduleName;
    private String moduleCode;
    private int courseId; // FK to Course

    public Module() {}

    public Module(int id, String moduleName, String moduleCode, int courseId) {
        this.id = id;
        this.moduleName = moduleName;
        this.moduleCode = moduleCode;
        this.courseId = courseId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public String getModuleCode() { return moduleCode; }
    public void setModuleCode(String moduleCode) { this.moduleCode = moduleCode; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    @Override
    public String toString() {
        return "Module{id=" + id + ", code='" + moduleCode + "', name='" + moduleName + "', courseId=" + courseId + "}";
    }
}
