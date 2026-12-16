// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.agent;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

public class SimpleAutoSprintTransformer implements ClassFileTransformer {
    private static final String HOOK_CLASS = "creamblyy/simpleautosprint/agent/SimpleAutoSprintHooks";

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (className == null || classfileBuffer == null) {
            return null;
        }
        boolean isPlayerSP = "bud".equals(className) || "net/minecraft/client/entity/EntityPlayerSP".equals(className);
        boolean isPlayer = "aed".equals(className) || "net/minecraft/entity/player/EntityPlayer".equals(className);
        if (!isPlayerSP && !isPlayer) {
            return null;
        }
        final boolean obf = "bud".equals(className) || "aed".equals(className);
        final boolean[] modified = new boolean[]{false};

        ClassReader cr = new ClassReader(classfileBuffer);
        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_MAXS);
        ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                String hook = null;
                if (isPlayerSP && "()V".equals(descriptor)
                        && ("n".equals(name) || "func_70636_d".equals(name) || "onLivingUpdate".equals(name))) {
                    hook = "onPlayerTick";
                } else if (isPlayer && (("(Lvg;)V".equals(descriptor) && "f".equals(name))
                        || ("(Lnet/minecraft/entity/Entity;)V".equals(descriptor)
                            && ("func_71059_n".equals(name) || "attackTargetEntityWithCurrentItem".equals(name))))) {
                    hook = "onPlayerAttack";
                }
                if (hook == null) {
                    return mv;
                }
                final String targetHook = hook;
                modified[0] = true;
                return new MethodVisitor(Opcodes.ASM9, mv) {
                    @Override
                    public void visitInsn(int opcode) {
                        if (opcode == Opcodes.RETURN) {
                            mv.visitVarInsn(Opcodes.ALOAD, 0);
                            mv.visitInsn(obf ? Opcodes.ICONST_1 : Opcodes.ICONST_0);
                            mv.visitMethodInsn(Opcodes.INVOKESTATIC, HOOK_CLASS, targetHook, "(Ljava/lang/Object;Z)V", false);
                        }
                        super.visitInsn(opcode);
                    }
                };
            }
        };
        cr.accept(cv, 0);
        return modified[0] ? cw.toByteArray() : null;
    }
}
