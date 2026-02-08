import java.io.BufferedInputStream;
import java.util.*;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;

class Main {
    static class Node{
        public Node parent;
        public LinkedList<Node> children;
        public Integer value;
        Node(){
            parent=null;
            children=new LinkedList<>();
        }
        void setValue(Integer value){
            this.value=value;
        }
    }
    static Node[] buildTree(int[] parents,int[] values){
        Node[] res=new Node[parents.length];
        for(int i=0;i<parents.length;i++){
            res[i]=new Node();
        }
        for(int i=0;i<parents.length;i++){
            if(parents[i]==-1) res[i].setValue(values[i]);
            else {
                res[i].parent=res[parents[i]];
                res[i].parent.children.addLast(res[i]);
                res[i].setValue(values[i]);
            }
        }
        return res;
    }
    static int[] delete(int idx,Node[] nodes){
        Node folder=nodes[idx];
        int[] res=new int[2];
        int size=folder.children.size();
        int value=folder.value;
        LinkedList<Node> newChildren=new LinkedList<>();
        res[1]=value;
        if(size==0) return res;
        for(int i=0;i<size;i++){
            Node child = folder.children.get(i);
            value+=child.value;
            for(int j=0;j<child.children.size();j++){
                child.children.get(j).parent=folder;
                newChildren.add(child.children.get(j));
            }
            child.parent=null;
        }
        folder.children=newChildren;
        res[0]=folder.children.size();
        res[1]=value;
        folder.value=value;
        return res;
    }
    static Integer search(Node node){
        if(node.parent!=null) return search(node.parent)+1;
        else return 1;
    }
    public static void main(String[] args) {
        Scanner in = new Scanner(new BufferedInputStream(System.in));
        int n,m;
        n=in.nextInt();m=in.nextInt();
        int[] parents=new int[n];
        int[] values=new int[n];
        parents[0]=-1;
        for(int i=1;i<n;i++){
            parents[i]= in.nextInt()-1;
        }
        for(int i=0;i<n;i++){
            values[i]= in.nextInt();
        }
        Node[] nodes = buildTree(parents,values);
        for(int i=0;i<m;i++){
            int op=in.nextInt();
            int idx= in.nextInt()-1;
            if(op==1) {
                int[] res = delete(idx, nodes);
                System.out.println(res[0]+" "+res[1]);
            }
            else {
                System.out.println(search(nodes[idx]));
            }
        }
        LinkedList<String> linkedList=new LinkedList<>();
    }
        //parent输入minus 1
}

//W*(K*QT)T*V