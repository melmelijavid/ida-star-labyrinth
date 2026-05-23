import java.util.Random;

public class Main {

    static int[][] maze;

    static int startX = 0;
    static int startY = 0;

    static int goalX = 6;
    static int goalY = 6;

    static int nodesExpanded = 0;//تعداد node هایی که الگوریتم بررسی کرده

    static int[] dx = {-1,1,0,0};
    static int[] dy = {0,0,-1,1};

    public static void main(String[] args) {

        generateRandomMaze(7,7);

        System.out.println("Maze:");
        printMaze();

        System.out.println("\nMaze size: " + maze.length + " x " + maze[0].length);

        long startTime = System.nanoTime();//زمان شروع اجرای الگوریتم رو ثبت میکنه

        Node start = new Node(
                startX,
                startY,
                0,
                heuristic(startX,startY),
                null
        );

        int threshold = start.h;//فعلاً فقط node هایی رو بررسی کن که cost شون کمتر از threshold باشه

        boolean[][] visited = new boolean[maze.length][maze[0].length];
        visited[startX][startY] = true;

        while(true){

            int temp = search(start,threshold,visited);

            if(temp == -1){

                System.out.println("\nPath found!");
                System.out.println("Nodes expanded: " + nodesExpanded);

                long endTime = System.nanoTime();// اینم زمان پایان اجرا
                System.out.println("Execution time: " + (endTime-startTime)/1000000.0 + " ms");
                 //مدت زمان اجرای الگوریتم. و تقسیم کردیم که از نانو تایم به میلی ثانیه چون دقیق تره
                break;
            }

            if(temp == Integer.MAX_VALUE){
                System.out.println("No path exists");
                break;
            }

            threshold = temp;
        }
    }

    static void generateRandomMaze(int rows,int cols){

        Random rand = new Random();

        maze = new int[rows][cols];

        for(int i=0;i<rows;i++){
            for(int j=0;j<cols;j++){

                if(rand.nextDouble() < 0.3) //سی درصد دیوار و هفتاد درصد مسیر
                    maze[i][j] = 1;
                else
                    maze[i][j] = 0;
            }
        }

        maze[startX][startY] = 0;//استارت و گل همیشه بازن و صفرن اگه دیوار بشه اصن نمتونه بره جلو
        maze[goalX][goalY] = 0;
    }

    static int heuristic(int x,int y){//فانکشن منهتن دیستنس
        return Math.abs(x-goalX)+Math.abs(y-goalY);//حساب میکنه یه نود چقد از هدفش دوره
    }

    static boolean isValid(int x,int y){

        if(x<0 || y<0 || x>=maze.length || y>=maze[0].length)
            return false;//این متده چک میکنه از ماز خارج نشیم و وارد دیوار نشیم

        if(maze[x][y]==1)
            return false;

        return true;
    }

    static void printMaze(){

        for(int i=0;i<maze.length;i++){

            for(int j=0;j<maze[0].length;j++){

                if(i==startX && j==startY)
                    System.out.print("S ");

                else if(i==goalX && j==goalY)
                    System.out.print("G ");

                else if(maze[i][j]==1)
                    System.out.print("# ");

                else
                    System.out.print(". ");
            }

            System.out.println();
        }
    }

    static void printPath(Node node){

        if(node==null)
            return;

        printPath(node.parent);

        if(node.parent!=null)
            System.out.print(" -> ");

        System.out.print("(" + node.x + "," + node.y + ")");
    }

    static void printPathOnMaze(Node node){

        char[][] display = new char[maze.length][maze[0].length];

        for(int i=0;i<maze.length;i++){
            for(int j=0;j<maze[0].length;j++){

                if(maze[i][j]==1)
                    display[i][j]='#';
                else
                    display[i][j]='.';
            }
        }

        Node current = node;

        while(current!=null){

            if(!(current.x==startX && current.y==startY) &&
                    !(current.x==goalX && current.y==goalY)){

                display[current.x][current.y]='*';
            }

            current=current.parent;
        }

        display[startX][startY]='S';
        display[goalX][goalY]='G';

        System.out.println("\nMaze with path:");

        for(int i=0;i<display.length;i++){
            for(int j=0;j<display[0].length;j++){

                System.out.print(display[i][j]+" ");
            }
            System.out.println();
        }
    }

    static int search(Node node,int threshold,boolean[][] visited){

        nodesExpanded++;//ینی چن تا نود رو اکسپلور کرد وقتی داشت گل رو سرچ میکرد

        int f=node.g+node.h;

        if(f>threshold)//اگه ترش هلد رد شد سرچ اون مسیر متوقف میشه
            return f;

        if(node.x==goalX && node.y==goalY){//وقتی به گل برسیم مسیر چاپ میشه و نمایش تعداد قدما

            System.out.println("\nGoal reached!");

            System.out.print("Path: ");
            printPath(node);//چاپ مسیر با استفاده از پرنت

            System.out.println("\nSteps: "+node.g);

            printPathOnMaze(node);

            return -1;
        }

        int min=Integer.MAX_VALUE;

        for(int i=0;i<4;i++){//برررسی همسایه ها

            int newX=node.x+dx[i];
            int newY=node.y+dy[i];

            if(isValid(newX,newY) && !visited[newX][newY]){

                visited[newX][newY]=true;

                Node next=new Node(//بع دبررسی همسایه ها ساختن نود جدید
                        newX,
                        newY,
                        node.g+1,
                        heuristic(newX,newY),
                        node
                );

                int temp=search(next,threshold,visited);

                if(temp==-1)
                    return -1;

                if(temp<min)
                    min=temp;

                visited[newX][newY]=false;
            }
        }

        return min;
    }
}
