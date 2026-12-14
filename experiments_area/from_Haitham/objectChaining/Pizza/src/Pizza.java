public class Pizza {
    private String name;
    private int num;
    private String size;

    public Pizza(String name) {
        this.name = name;
    }

    public Pizza setName(String name) {
        this.name = name;
        return this;
    }

    public Pizza setNum(int num) {
        this.num = num;
        return this;
    }

    public Pizza setSize(String size) {
        this.size = size;
        return this;
    }
    public String describe(){
        return "%s, %d, %s".formatted(name,num,size);
    }
}
