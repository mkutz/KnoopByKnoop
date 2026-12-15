import sys,math,re
def d(a,b):
    k=111320; return math.hypot((a[0]-b[0])*k,(a[1]-b[1])*k*math.cos(math.radians(a[0])))
def courses(path):
    out={}
    for l in open(path):
        if l.startswith('COURSE'):
            p=l.split(); leg=int(p[1]); pts=[tuple(map(float,x.split(','))) for x in p[3:]]
            acc=[0]; 
            for a,b in zip(pts,pts[1:]): acc.append(acc[-1]+d(a,b))
            out[leg]=(p[2],pts,acc)
    return out
if __name__=='__main__':
    for leg,(name,pts,acc) in courses(sys.argv[1]).items():
        print(leg,name,round(acc[-1]),' '.join(f'{round(m)}@{p[0]:.5f},{p[1]:.5f}' for p,m in zip(pts,acc))[:900])
