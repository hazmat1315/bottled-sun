CH=[]
def C(key,title,sub,icon,group,tier):
    CH.append(dict(key=key,title=title,sub=sub,icon=icon,group=group,tier=tier,q=[]))
def Q(key,title,sub,desc,tasks,rewards,deps,opt=False,shape=None,size=None,icon=None,anydep=False,repeat=False,tier=None,pos=None,hide=False):
    CH[-1]["q"].append(dict(key=key,title=title,sub=sub,desc=desc,tasks=tasks,rewards=rewards,deps=deps,opt=opt,shape=shape,size=size,icon=icon,anydep=anydep,repeat=repeat,tier=tier,pos=pos,hide=hide))
