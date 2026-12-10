package maxhyper.dtalexscaves.model;

/** Geometry and direction math, independent of Minecraft so it can be checked headlessly. */
public final class ThornwoodShapeMath {
    private ThornwoodShapeMath() {}
    /** Native surface roots sit at Y=0, not at the branch centre Y=8.
     * Only the two upper corners of flat roots carry exposed spines.
     * HIGH connectors use the native clipped column at the block edge.
     */
    public static java.util.List<float[][]> rootQuads(int radius,int axis,boolean grounded,int[] connections,boolean[] high) {
        var result=new java.util.ArrayList<float[][]>();
        if(grounded)for(int[] segment:junctionSegments(radius,axis,connections)){
            for(int side=0;side<4;side++){
                if(segment[1]==0?side<2:side!=1&&side!=2)continue;
                for(boolean back:new boolean[]{false,true}){
                    float[][] q=spineQuad(segment[0],segment[1],side,segment[2],segment[3],back);
                    for(float[] p:q)p[1]+=segment[0]/16f-.5f;
                    result.add(q);
                }
            }
        }
        if(radius<8)for(int direction=2;direction<6;direction++){
            int r=Math.min(radius,connections[direction]);
            if(r<=0||!high[direction])continue;
            int dx=direction==4?-7:direction==5?7:0,dz=direction==2?-7:direction==3?7:0;
            float xmin=Math.max(0,8-r+dx),xmax=Math.min(16,8+r+dx);
            float zmin=Math.max(0,8-r+dz),zmax=Math.min(16,8+r+dz);
            for(int part=0;part<2;part++){
                int start=part==0?2*r:16,end=part==0?16:16+2*r;
                if(end-start<3)continue;
                for(int side=0;side<4;side++)for(boolean back:new boolean[]{false,true}){
                    float[][] q=spineQuad(r,1,side,start,end,back);
                    int sx=side==1||side==2?1:-1,sz=side>=2?1:-1;
                    for(float[] p:q){
                        float reach=p[3]/2f*(float)Math.sqrt(2);
                        p[0]=((sx<0?xmin:xmax)+sx*reach)/16f;
                        p[2]=((sz<0?zmin:zmax)+sz*reach)/16f;
                        p[4]+=part*16;
                    }
                    result.add(q);
                }
            }
        }
        return result;
    }
    /** Core strips plus every exposed connection sleeve, including side branches.
     * Each entry is {radius, coordinateAxis, startPixel, endPixel}.
     * Direction order matches Minecraft: down/up, north/south, west/east.
     */
    public static int[][] junctionSegments(int radius,int coreAxis,int[] connections) {
        var result=new java.util.ArrayList<int[]>();
        int corePair=coreAxis==1?0:coreAxis==2?1:2;
        for(int[] segment:spineSegments(radius,connections[corePair*2],connections[corePair*2+1]))
            result.add(new int[]{segment[0],coreAxis,segment[1],segment[2]});
        for(int pair=0;pair<3;pair++){
            if(pair==corePair)continue;
            int axis=pair==0?1:pair==1?2:0;
            for(int sign=0;sign<2;sign++){
                int sleeve=Math.min(radius,connections[pair*2+sign]);
                int start=sign==0?0:8+radius,end=sign==0?8-radius:16;
                // Hidden portions stay inside the core. Preserve the existing
                // phase and fragment rule on the exposed portion of the sleeve.
                if(sleeve>0&&end-start>=3)result.add(new int[]{sleeve,axis,start,end});
            }
        }
        return result.toArray(int[][]::new);
    }
    /** Exact occupied intervals of the core and its two axial sleeves, in model pixels. */
    public static int[][] spineSegments(int radius,int negative,int positive) {
        var result=new java.util.ArrayList<int[]>();
        int lo=8-radius,hi=8+radius;
        if(negative>0&&lo>0)result.add(new int[]{Math.min(radius,negative),0,lo});
        result.add(new int[]{radius,lo,hi});
        if(positive>0&&hi<16)result.add(new int[]{Math.min(radius,positive),hi,16});
        for(int i=1;i<result.size();){
            int[] a=result.get(i-1),b=result.get(i);
            if(a[0]==b[0]&&a[2]==b[1]){a[2]=b[2];result.remove(i);}else i++;
        }
        // A 1-2 pixel sleeve can sample only the opaque base column and look
        // like a stray line. Keep the four-pixel spacing, omit these fragments.
        result.removeIf(segment->segment[2]-segment[1]<3);
        return result.toArray(int[][]::new);
    }
    /** XYZ in blocks, UV in source texture pixels. U=0 is always the wood edge. */
    public static float[][] spineQuad(int radius,int axis,int side,int start,int end,boolean back) {
        int sx=side==1||side==2?1:-1,sz=side>=2?1:-1;
        float cx=8+sx*radius,cz=8+sz*radius,d=(float)Math.sqrt(2);
        float[][] raw={{cx,start,cz,0,start},{cx+sx*d,start,cz+sz*d,2,start},
            {cx+sx*d,end,cz+sz*d,2,end},{cx,end,cz,0,end}};
        float[][] result=new float[4][5];
        for(int i=0;i<4;i++){
            float[] p=raw[back?3-i:i],xyz=orient(p,axis);
            result[i]=new float[]{xyz[0]/16f,xyz[1]/16f,xyz[2]/16f,p[3],16-p[4]};
        }
        return result;
    }
    public static int mixedHash(int hash, int weight) {
        hash ^= hash >>> 16; hash *= 0x7feb352d;
        hash ^= hash >>> 15; hash *= 0x846ca68b;
        hash ^= hash >>> 16;
        return Math.floorMod(hash, weight);
    }
    public static float[] rotationOriginBlocks(float[] plane) {
        return new float[]{plane[6]/16f,plane[7]/16f,plane[8]/16f};
    }
    public static int limitStraightDirection(int current,int origin,int selected,int steps,int hash) {
        return limitStraightDirection(current,origin,selected,steps,hash,1);
    }
    public static int limitStraightDirection(int current,int origin,int selected,int steps,int hash,int vertical) {
        if(steps%3!=0||selected!=current)return selected;
        int result=current>=2?vertical:2+Math.floorMod(hash,4);
        if(result==origin)result=2+Math.floorMod(result-1,4);
        return result;
    }
    public static void twist(int[] probabilities, int up, int origin, int target) {
        if (up == origin) return;
        if (target == origin) target = 2 + (target - 2 + 1) % 4;
        int value = probabilities[up];
        probabilities[up] = probabilities[target];
        probabilities[target] = value;
        probabilities[origin] = 0;
    }
    /** from, to, rotation origin, angle and plane normal axis; axis X=0,Y=1,Z=2. */
    public static float[] spinePlane(int radius, int axis, int side) {
        int sx = side == 1 || side == 2 ? 1 : -1;
        int sz = side >= 2 ? 1 : -1;
        float cx = 8 + sx * radius, cz = 8 + sz * radius;
        float[] from = orient(new float[]{cx + (sx < 0 ? -2 : 0), 0, cz}, axis);
        float[] to = orient(new float[]{cx + (sx > 0 ? 2 : 0), 16, cz}, axis);
        float[] origin = orient(new float[]{cx, 8, cz}, axis);
        return new float[]{from[0],from[1],from[2],to[0],to[1],to[2],origin[0],origin[1],origin[2],
            side % 2 == 0 ? -45 : 45, axis == 0 ? 1 : axis == 1 ? 2 : 0};
    }
    private static float[] orient(float[] point, int axis) {
        if (axis == 0) return new float[]{point[1],point[2],point[0]};
        if (axis == 2) return new float[]{point[2],point[0],point[1]};
        return point;
    }
}
