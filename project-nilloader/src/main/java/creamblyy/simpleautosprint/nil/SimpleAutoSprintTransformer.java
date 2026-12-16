// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 creamblyy

package creamblyy.simpleautosprint.nil;

import nilloader.api.ASMTransformer;
import nilloader.api.lib.asm.Opcodes;
import nilloader.api.lib.asm.tree.AbstractInsnNode;
import nilloader.api.lib.asm.tree.ClassNode;
import nilloader.api.lib.asm.tree.InsnList;
import nilloader.api.lib.asm.tree.InsnNode;
import nilloader.api.lib.asm.tree.MethodInsnNode;
import nilloader.api.lib.asm.tree.MethodNode;
import nilloader.api.lib.asm.tree.VarInsnNode;

public class SimpleAutoSprintTransformer implements ASMTransformer {
    private static final String HOOK_CLASS = "creamblyy/simpleautosprint/nil/SimpleAutoSprintHooks";

    @Override
    public boolean canTransform(ClassLoader loader, String className) {
        return "bud".equals(className)
            || "net/minecraft/client/entity/EntityPlayerSP".equals(className)
            || "aed".equals(className)
            || "net/minecraft/entity/player/EntityPlayer".equals(className);
    }

    @Override
    public boolean transform(ClassLoader loader, ClassNode clazz) {
        boolean obf = "bud".equals(clazz.name) || "aed".equals(clazz.name);
        boolean modified = false;

        if ("bud".equals(clazz.name) || "net/minecraft/client/entity/EntityPlayerSP".equals(clazz.name)) {
            for (MethodNode method : clazz.methods) {
                if ("()V".equals(method.desc)
                        && ("n".equals(method.name) || "func_70636_d".equals(method.name) || "onLivingUpdate".equals(method.name))) {
                    injectAtReturns(method, "onPlayerTick", obf);
                    modified = true;
                }
            }
        } else if ("aed".equals(clazz.name) || "net/minecraft/entity/player/EntityPlayer".equals(clazz.name)) {
            for (MethodNode method : clazz.methods) {
                if (("(Lvg;)V".equals(method.desc) && "f".equals(method.name))
                        || ("(Lnet/minecraft/entity/Entity;)V".equals(method.desc)
                            && ("func_71059_n".equals(method.name) || "attackTargetEntityWithCurrentItem".equals(method.name)))) {
                    injectAtReturns(method, "onPlayerAttack", obf);
                    modified = true;
                }
            }
        }
        return modified;
    }

    private void injectAtReturns(MethodNode method, String hookMethod, boolean obf) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn.getOpcode() == Opcodes.RETURN) {
                InsnList list = new InsnList();
                list.add(new VarInsnNode(Opcodes.ALOAD, 0));
                list.add(new InsnNode(obf ? Opcodes.ICONST_1 : Opcodes.ICONST_0));
                list.add(new MethodInsnNode(
                    Opcodes.INVOKESTATIC,
                    HOOK_CLASS,
                    hookMethod,
                    "(Ljava/lang/Object;Z)V",
                    false
                ));
                method.instructions.insertBefore(insn, list);
            }
        }
    }
}
