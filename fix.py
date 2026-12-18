import zipfile, glob
j = glob.glob('.gradle/loom-cache/**/*minecraft*merged*.jar', recursive=True)[0]
names = set(zipfile.ZipFile(j).namelist())
rt = 'net.minecraft.client.renderer.rendertype.RenderTypes' if 'net/minecraft/client/renderer/rendertype/RenderTypes.class' in names else 'net.minecraft.client.renderer.rendertype.RenderType'
cls = rt.split('.')[-1]
p = 'src/client/java/solstice/made/by/rajwaterx_/client/SolsticeClientClient.java'
s = open(p).read().replace('net.minecraft.client.renderer.RenderType', rt).replace('RenderType.lines()', cls + '.lines()').replace('LevelRenderer.renderLineBox(', 'drawBox(')
box = '    private static void drawBox(PoseStack s, VertexConsumer v, net.minecraft.world.phys.AABB b, float r, float g, float bl, float a) { double[][] e = {{b.minX,b.minY,b.minZ,b.maxX,b.minY,b.minZ},{b.maxX,b.minY,b.minZ,b.maxX,b.minY,b.maxZ},{b.maxX,b.minY,b.maxZ,b.minX,b.minY,b.maxZ},{b.minX,b.minY,b.maxZ,b.minX,b.minY,b.minZ},{b.minX,b.maxY,b.minZ,b.maxX,b.maxY,b.minZ},{b.maxX,b.maxY,b.minZ,b.maxX,b.maxY,b.maxZ},{b.maxX,b.maxY,b.maxZ,b.minX,b.maxY,b.maxZ},{b.minX,b.maxY,b.maxZ,b.minX,b.maxY,b.minZ},{b.minX,b.minY,b.minZ,b.minX,b.maxY,b.minZ},{b.maxX,b.minY,b.minZ,b.maxX,b.maxY,b.minZ},{b.maxX,b.minY,b.maxZ,b.maxX,b.maxY,b.maxZ},{b.minX,b.minY,b.maxZ,b.minX,b.maxY,b.maxZ}}; for (double[] l : e) { v.addVertex(s.last(),(float)l[0],(float)l[1],(float)l[2]).setColor(r,g,bl,a).setNormal(s.last(),0,1,0); v.addVertex(s.last(),(float)l[3],(float)l[4],(float)l[5]).setColor(r,g,bl,a).setNormal(s.last(),0,1,0); } }\n'
s = s.replace('    private static void drawVerticalLine', box + '    private static void drawVerticalLine')
open(p, 'w').write(s)
