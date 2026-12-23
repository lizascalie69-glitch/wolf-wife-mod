package wolfwife;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;

/** Her body is read from wifemodel.txt, one box per line. */
public class WifeModel extends BipedEntityModel<WifeEntity> {
    private static final String[] PARENTS = {"head", "body", "left_arm", "right_arm", "left_leg", "right_leg"};
    private final Map<String, ModelPart> groups = new HashMap<>();

    public static TexturedModelData data() {
        ModelData data = BipedEntityModel.getModelData(Dilation.NONE, 0f);
        ModelPartData root = data.getRoot();
        for (String p : PARENTS) root.addChild(p, ModelPartBuilder.create(), ModelTransform.NONE);
        root.addChild("hat", ModelPartBuilder.create(), ModelTransform.NONE);
        Map<String, ModelPartData> made = new HashMap<>();
        int i = 0;
        for (String[] f : lines()) {
            ModelPartData group = made.computeIfAbsent(f[0] + "/" + f[1], k -> root.getChild(f[0]).addChild(f[1],
                ModelPartBuilder.create(), ModelTransform.pivot(n(f[2]), n(f[3]), n(f[4]))));
            float w = n(f[8]), h = n(f[9]), d = n(f[10]);
            group.addChild("b" + i++, ModelPartBuilder.create().uv(Integer.parseInt(f[11]), Integer.parseInt(f[12]))
                    .cuboid(-w / 2, -h / 2, -d / 2, w, h, d),
                ModelTransform.of(n(f[5]), n(f[6]), n(f[7]), n(f[13]), 0f, n(f[14])));
        }
        return TexturedModelData.of(data, 256, 256);
    }

    private static float n(String s) { return Float.parseFloat(s); }

    private static List<String[]> lines() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(WifeModel.class.getResourceAsStream("/wifemodel.txt")), StandardCharsets.UTF_8))) {
            return in.lines().filter(l -> !l.isBlank()).map(l -> l.trim().split(" ")).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public WifeModel(ModelPart root) {
        super(root);
        Set<String> seen = new HashSet<>();
        for (String[] f : lines()) {
            String key = f[0] + "/" + f[1];
            if (seen.add(key)) groups.put(key, root.getChild(f[0]).getChild(f[1]));
        }
    }

    private boolean shows(WifeEntity e, String g) {
        int sp = e.species(), hair = e.hair(), o = e.outfit();
        if (g.equals("base")) return true;
        if (o == 2 && sp != 1 && (g.startsWith("lear") || g.startsWith("rear"))) return false;   // ears under the hat
        for (String prefix : new String[] {"sp", "foot", "tail", "lear", "rear", "fluff"}) {
            if (g.startsWith(prefix)) return g.equals(prefix + sp);
        }
        if (g.startsWith("hair")) return g.equals("hair" + hair);
        if (g.startsWith("flow")) return g.equals("flow" + hair);
        boolean bare = o == 5 || o == 6;
        return switch (g) {
            case "torso" -> o != 4;
            case "blouse" -> o == 4;
            case "waist" -> o != 4 && o != 6;
            case "waistw" -> o == 4;
            case "waistf" -> o == 6;
            case "hips" -> true;
            case "skirt" -> o == 0 || o == 2 || o == 3;
            case "gown" -> o == 1 || o == 2;
            case "pencil" -> o == 4;
            case "trim" -> o == 0 || o == 1 || o == 2;
            case "ruff" -> o == 0 || o == 1;
            case "collar" -> o == 4;
            case "apron", "maidhat" -> o == 3;
            case "witchhat" -> o == 2;
            case "armc" -> !bare && o != 4;
            case "armf", "shorts" -> bare;
            case "armw" -> o == 4;
            default -> true;
        };
    }

    private void turn(String key, float pitch, float yaw, float roll) {
        ModelPart p = groups.get(key);
        if (p != null) {
            p.pitch = pitch;
            p.yaw = yaw;
            p.roll = roll;
        }
    }

    @Override
    public void setAngles(WifeEntity e, float limb, float dist, float age, float yaw, float pitch) {
        super.setAngles(e, limb, dist, age, yaw, pitch);
        groups.forEach((key, part) -> part.visible = shows(e, key.substring(key.indexOf('/') + 1)));

        // Her shoulders and hips sit in different places from a player's
        head.pivotY = -1.3f;
        body.pivotY = 0f;
        leftArm.pivotX = 5f;
        rightArm.pivotX = -5f;
        leftArm.pivotY = rightArm.pivotY = 0.5f;
        leftLeg.pivotX = 2.35f;
        rightLeg.pivotX = -2.35f;
        leftLeg.pivotY = rightLeg.pivotY = 10.5f;
        leftLeg.pitch *= 0.6f;
        rightLeg.pitch *= 0.6f;
        if (e.outfit() == 1 || e.outfit() == 2) {
            leftLeg.pitch *= 0.4f;
            rightLeg.pitch *= 0.4f;
        }

        float curve = 0.85f + 0.03f * e.build();
        for (String g : new String[] {"hips", "skirt", "gown", "pencil"}) {
            ModelPart p = groups.get("body/" + g);
            if (p != null) p.xScale = p.zScale = curve;
        }

        // Long hair hangs down her back while her head turns
        for (int i = 0; i < 5; i++) turn("head/flow" + i, -head.pitch, -head.yaw, 0f);
        float sway = (float) Math.sin(age * 0.12f);
        for (int i = 0; i < 4; i++) turn("body/tail" + i, (float) Math.sin(age * 0.07f) * 0.08f, sway * 0.35f, 0f);
        float twitch = age % 90 < 8 ? (float) Math.sin(age * 1.6f) * 0.22f : 0f;
        for (int i : new int[] {0, 1, 3}) {
            turn("head/lear" + i, 0f, 0f, twitch);
            turn("head/rear" + i, 0f, 0f, -twitch * 0.5f);
        }

        if (handSwingProgress > 0f) {
            float s = (float) Math.sin(handSwingProgress * Math.PI);
            rightArm.pitch -= s * 1.8f;
            rightArm.roll += s * 0.35f;
            body.yaw += s * 0.25f;
        }
        switch (e.action()) {
            case 1 -> head.pitch = 0.45f;                       // kiss
            case 2 -> arms(-1.4f, 0.5f);                        // hug
            case 3 -> arms(-3.0f, -0.15f);                      // holding an enemy overhead
            case 4 -> arms(-0.6f, -0.3f);                       // the throw
            default -> {
                if (e.hasPassengers()) arms(-1.25f, 0.3f);      // carrying you
            }
        }
        if (e.isInSittingPose()) {
            head.pivotY += 9.5f;
            body.pivotY += 9.5f;
            leftArm.pivotY += 9.5f;
            rightArm.pivotY += 9.5f;
            leftLeg.pivotY += 9f;
            rightLeg.pivotY += 9f;
            leftLeg.pitch = rightLeg.pitch = -1.5f;
            leftLeg.yaw = -0.25f;
            rightLeg.yaw = 0.25f;
        }
        hat.copyTransform(head);
    }

    private void arms(float pitch, float inward) {
        leftArm.pitch = rightArm.pitch = pitch;
        leftArm.yaw = inward;
        rightArm.yaw = -inward;
    }

    @Override
    public void setArmAngle(Arm arm, MatrixStack matrices) {
        super.setArmAngle(arm, matrices);
        matrices.translate((arm == Arm.LEFT ? 2.6 : -2.6) / 16.0, 0.0, 0.0);
    }
}
