import shapes as S, proto as P
from checks import leak_count, sym, norm
print('proto symmetry / leaks')
for n in (1,2,3,4,5,8,9,15,16,31):
    c=P.cone(0,0,0,n,n,n); p=P.pyramid(0,0,0,n,n,n); e=P.ellipsoid(0,0,0,n,n,n)
    print(n+1,'cone',len(c),sym(c,0),sym(c,2),'pyr',len(p),sym(p,0),sym(p,2),'ell',len(e),sym(e,0),'vs current sphere diff',len(e^S.sphere(0,0,0,n,n,n)),
          'base==circle', {(x,z) for x,y,z in c if y==0}=={(x,z) for x,y,z in S.circle(0,0,0,n,n)})
for (r,h) in ((4,12),(8,8),(12,4),(16,5),(9,3),(20,6),(5,20)):
    print(r+1,h+1,'cone leak',leak_count(P.cone(0,0,0,r,r,h,False),P.cone(0,0,0,r,r,h)),'pyr leak',leak_count(P.pyramid(0,0,0,r,r,h,False),P.pyramid(0,0,0,r,r,h)),
      'cone blocks cur/new hollow',len(S.cone(0,0,0,r,r,h,True,False)),len(P.cone(0,0,0,r,r,h,False)),'pyr',len(S.pyramid(0,0,0,r,r,h,False)),len(P.pyramid(0,0,0,r,r,h,False)))
for (a,b) in ((16,6),(20,8)):
    print('ell leak',leak_count(P.ellipsoid(0,0,0,a,a,b,False),P.ellipsoid(0,0,0,a,a,b)))
print('pyramid step heights 9x9 h=21: current',[sum(1 for v in S.pyramid(0,0,0,8,8,20) if v[1]==y and v[2]==4) for y in range(21)])
print('proposed',[sum(1 for v in P.pyramid(0,0,0,8,8,20) if v[1]==y and v[2]==4) for y in range(21)])
print('cone 7 h=20 widths current',[sum(1 for v in S.cone(0,0,0,6,6,19) if v[1]==y and v[2]==3) for y in range(20)])
print('proposed',[sum(1 for v in P.cone(0,0,0,6,6,19) if v[1]==y and v[2]==3) for y in range(20)])
for tt in (P.MOUND,P.SLOPE,P.FLAT,P.MOUNTAIN,P.WALL):
    for (r,h) in ((16,8),(24,20),(40,30)):
        cnt=P.terrain_counts(0,64,0,r,r,64+h,tt,True,30)
        sp=g=big=0
        for (x,z),c in cnt.items():
            nb=[cnt.get((x+a,z+b),0) for a,b in ((1,0),(-1,0),(0,1),(0,-1))]
            if c-max(nb)>=2: sp+=1
            if max(abs(c-n) for n in nb)>=4: big+=1
        hol=P.terrain(0,64,0,r,r,64+h,tt,True,30,False); sol=P.terrain(0,64,0,r,r,64+h,tt,True,30)
        print(f'{tt:8s} d={r+1} H={h}: cols {len(cnt)} max {max(cnt.values())} (limit {h+1}) pillars>=2 {sp} cliffs>=4 {big} blocks full {len(sol)} surface {len(hol)} leak {leak_count(hol|{(x,63,z) for (x,z) in cnt},sol)}')
