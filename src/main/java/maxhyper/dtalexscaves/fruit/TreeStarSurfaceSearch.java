package maxhyper.dtalexscaves.fruit;

import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

/** Bounded canopy search shared by generation and its headless regression test. */
public final class TreeStarSurfaceSearch {
    private TreeStarSurfaceSearch(){}
    public record Pos(int x,int y,int z){
        public Pos move(int face){return switch(face){
            case 0->new Pos(x,y-1,z);case 1->new Pos(x,y+1,z);
            case 2->new Pos(x,y,z-1);case 3->new Pos(x,y,z+1);
            case 4->new Pos(x-1,y,z);case 5->new Pos(x+1,y,z);
            default->throw new IllegalArgumentException("Invalid face");};}
    }
    public record Placement(Pos pos,int facing){}
    public static Placement find(Pos anchor,IntUnaryOperator random,Predicate<Pos> leaves,Predicate<Pos> empty){
        int first=random.applyAsInt(6);
        for(int attempt=0;attempt<36;attempt++){
            Pos leaf=new Pos(anchor.x+random.applyAsInt(7)-3,anchor.y+random.applyAsInt(7)-3,anchor.z+random.applyAsInt(7)-3);
            if(!leaves.test(leaf))continue;
            int face=(first+attempt)%6;
            for(int distance=0;distance<9;distance++){
                Pos next=leaf.move(face);
                if(leaves.test(next)){leaf=next;continue;}
                if(empty.test(next))return new Placement(next,face);
                break;
            }
        }
        return null;
    }
}
