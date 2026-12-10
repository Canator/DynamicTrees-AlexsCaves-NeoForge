package maxhyper.dtalexscaves.fruit;

/** Rotate the native DOWN fruit shape exactly like the AC six-face block models. */
public final class TreeStarMath {
    private TreeStarMath(){}
    public static double[] point(double x,double y,double z,int facing){
        return switch(facing){
            case 0->new double[]{x,y,z};
            case 1->new double[]{x,1-y,1-z};
            case 2->new double[]{x,1-z,y};
            case 3->new double[]{x,z,1-y};
            case 4->new double[]{y,1-z,1-x};
            case 5->new double[]{1-y,1-z,x};
            default->throw new IllegalArgumentException("Invalid face");
        };
    }
    public static double[] box(double[] bounds,int facing){
        double[] out={1,1,1,0,0,0};
        for(int mask=0;mask<8;mask++){
            double[] p=point(bounds[(mask&1)==0?0:3],bounds[(mask&2)==0?1:4],bounds[(mask&4)==0?2:5],facing);
            for(int c=0;c<3;c++){out[c]=Math.min(out[c],p[c]);out[c+3]=Math.max(out[c+3],p[c]);}
        }
        return out;
    }
}
