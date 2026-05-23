public class Node {

    int x;//موقعیت
    int y;

    int g; // هزینه طی شده
    int h; // heuristic

    Node parent;//مسیر قبلی

    public Node(int x, int y, int g, int h, Node parent) {
        this.x = x;
        this.y = y;
        this.g = g;
        this.h = h;
        this.parent = parent;//از کجا اومدیم به این نود
    }

    public int f() {
        return g + h;
    }

}