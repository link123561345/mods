import sys,os,math
os.chdir("/home/claude/mods"); exec(open("tools/gen_more.py").read())
import moderngl
ctx=moderngl.create_standalone_context(backend="egl",require=330); ctx.enable(moderngl.DEPTH_TEST)
prog=ctx.program(vertex_shader="#version 330\nin vec3 p;in vec2 t;in float s;uniform mat4 m;out vec2 uv;out float sh;void main(){gl_Position=m*vec4(p,1);uv=t;sh=s;}",fragment_shader="#version 330\nuniform sampler2D x;in vec2 uv;in float sh;out vec4 c;void main(){c=texture(x,uv);if(c.a<.1)discard;c.rgb*=sh;}")
def Rm(r):
    a,b,c=r; X=np.array([[1,0,0],[0,math.cos(a),-math.sin(a)],[0,math.sin(a),math.cos(a)]]);Y=np.array([[math.cos(b),0,math.sin(b)],[0,1,0],[-math.sin(b),0,math.cos(b)]]);Z=np.array([[math.cos(c),-math.sin(c),0],[math.sin(c),math.cos(c),0],[0,0,1]]); return Z@Y@X
def shot(name,size,yaw=.7,pitch=.45,old=False,ss=1):
    v=[]
    for pv,rot,c,(u,vv,w,h,d) in GEOM[name]:
        M=Rm(rot); x0,y0,z0=c[1],c[2],c[3]; x1,y1,z1=x0+c[4],y0+c[5],z0+c[6]
        def P(x,y,z):  # java-координаты: y вниз; затем отражение x,y как в игре
            q=np.array([x-pv[0],-(y-pv[1]),z-pv[2]]); q=M@q; return (-(q[0]+pv[0]),-(q[1])+pv[1],q[2]+pv[2])
        F=[("up",[(x0,y1,z1),(x1,y1,z1),(x1,y1,z0),(x0,y1,z0)],(u+d,vv,w,d),1.),("down",[(x0,y0,z0),(x1,y0,z0),(x1,y0,z1),(x0,y0,z1)],(u+d+w,vv,w,d),.5),("right",[(x0,y1,z1),(x0,y1,z0),(x0,y0,z0),(x0,y0,z1)],(u,vv+d,d,h),.7),("front",[(x0,y1,z0),(x1,y1,z0),(x1,y0,z0),(x0,y0,z0)],(u+d,vv+d,w,h),.85),("left",[(x1,y1,z0),(x1,y1,z1),(x1,y0,z1),(x1,y0,z0)],(u+d+w,vv+d,d,h),.7),("back",[(x1,y1,z1),(x0,y1,z1),(x0,y0,z1),(x1,y0,z1)],(u+2*d+w,vv+d,w,h),.8)]
        for _,q,(a,b,fw,fh),s in F:
            uv=[(a,b),(a+fw,b),(a+fw,b+fh),(a,b+fh)]
            for k in (0,1,2,0,2,3): v+=[*P(*q[k]),uv[k][0]/256,uv[k][1]/256,s]
    V=np.array(v,'f4').reshape(-1,6); cy,sy,cp,sp=math.cos(yaw),math.sin(yaw),math.cos(pitch),math.sin(pitch)
    # модель смотрит в -z; камера спереди сбоку
    R1=np.array([[-cy,0,sy],[0,1,0],[-sy,0,-cy]]); R2=np.array([[1,0,0],[0,cp,-sp],[0,sp,cp]]); S=R2@R1; Q=V[:,:3]@S.T; lo,hi=Q.min(0),Q.max(0); k=1.9/max(hi[0]-lo[0],hi[1]-lo[1]); m=np.eye(4); m[:3,:3]=S*k; m[:3,3]=-(lo+hi)/2*k; m[2]*=-.4
    fb=ctx.framebuffer([ctx.texture((size,size),4)],ctx.depth_renderbuffer((size,size))); fb.use(); fb.clear(0,0,0,0)
    im=Image.open(A+f"textures/entity/{name}{'_old' if old else ''}.png"); t=ctx.texture(im.size,4,im.tobytes()); t.filter=(moderngl.NEAREST,)*2; t.use()
    prog["m"].write(m.T.astype('f4').tobytes()); ctx.vertex_array(prog,[(ctx.buffer(V.tobytes()),"3f 2f 1f","p","t","s")]).render()
    return Image.frombytes("RGBA",(size,size),fb.read(components=4)).transpose(Image.FLIP_TOP_BOTTOM)
for n in ROVERS: shot(n,32,.75,.5).save(A+f"textures/item/{n}.png"); item_flat(n)
img=Image.new("RGB",(5*330,2*330+170),(70,80,100))
for k,n in enumerate(ROVERS):
    a=shot(n,320); img.paste(a,(k*330,0),a); a=shot(n,320,.75+math.pi*.9,.35,True); img.paste(a,(k*330,330),a); a=Image.open(A+f"textures/item/{n}.png").resize((160,160),0); img.paste(a,(k*330,665),a)
img.save("/tmp/r/rovers.png")
fs=[f"block/{n}" for n in list(ORE3)+["mars_stone","mars_stone_1","mars_stone_2","mars_stone_3","mars_regolith_1","mars_sand_2","mars_bricks_1","mars_bricks_2","mars_basalt_1","hull_plating_2","ember_bloom","night_bell","rust_fern","glass_reed_top","glass_reed_bottom","oxy_bush_0","oxy_bush_2","oxy_bush_3","ancient_soil_top","ancient_soil_side","assembly_table_top","assembly_table_front"]]+["item/"+n for n in ("oxyfruit","earth_record","data_crystal","sun_idol","clay_doll","ancient_coin","rover_wheel","rover_chassis","rover_battery","rover_core","camera_mast","drill_head","solar_wing")]
img=Image.new("RGB",(12*100,(len(fs)+11)//12*100),(60,64,72))
for k,f in enumerate(fs): im=Image.open(A+f"textures/{f}.png").convert("RGBA").resize((96,96),0); img.paste(im,(k%12*100,k//12*100),im)
img.save("/tmp/r/tex.png")
