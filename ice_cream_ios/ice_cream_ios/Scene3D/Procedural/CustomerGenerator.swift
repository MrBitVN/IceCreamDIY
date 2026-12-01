import SceneKit
import UIKit

struct CustomerVariantColors {
    let name: String
    let skinColor: UIColor
    let hairColor: UIColor
    let shirtColor: UIColor
    let innerShirtColor: UIColor?
    let hasSunglasses: Bool
    let hasLongHair: Bool
}

final class CustomerGenerator {

    static let variants: [CustomerVariantColors] = [
        // Variant 0: Cool Girl with Purple/Blue Hair & Sunglasses (Image 7)
        CustomerVariantColors(
            name: "Cool Girl",
            skinColor: UIColor(red: 0.96, green: 0.82, blue: 0.72, alpha: 1.0),
            hairColor: UIColor(red: 0.35, green: 0.40, blue: 0.75, alpha: 1.0),
            shirtColor: UIColor(red: 0.22, green: 0.84, blue: 0.76, alpha: 1.0),
            innerShirtColor: nil,
            hasSunglasses: true,
            hasLongHair: true
        ),
        // Variant 1: Hipster Guy with Burgundy Jacket & Mint Shirt (Image 6)
        CustomerVariantColors(
            name: "Hipster Guy",
            skinColor: UIColor(red: 0.72, green: 0.52, blue: 0.40, alpha: 1.0),
            hairColor: UIColor(red: 0.24, green: 0.20, blue: 0.18, alpha: 1.0),
            shirtColor: UIColor(red: 0.65, green: 0.22, blue: 0.24, alpha: 1.0),
            innerShirtColor: UIColor(red: 0.24, green: 0.80, blue: 0.68, alpha: 1.0),
            hasSunglasses: false,
            hasLongHair: false
        ),
        // Variant 2: Sunny Blonde with Coral Top
        CustomerVariantColors(
            name: "Sunny Blonde",
            skinColor: UIColor(red: 0.96, green: 0.84, blue: 0.74, alpha: 1.0),
            hairColor: UIColor(red: 0.94, green: 0.82, blue: 0.38, alpha: 1.0),
            shirtColor: UIColor(red: 0.95, green: 0.45, blue: 0.52, alpha: 1.0),
            innerShirtColor: nil,
            hasSunglasses: false,
            hasLongHair: true
        ),
        // Variant 3: Trendy Guy with Yellow Polo & Shades
        CustomerVariantColors(
            name: "Trendy Guy",
            skinColor: UIColor(red: 0.82, green: 0.64, blue: 0.52, alpha: 1.0),
            hairColor: UIColor(red: 0.42, green: 0.28, blue: 0.18, alpha: 1.0),
            shirtColor: UIColor(red: 0.95, green: 0.72, blue: 0.18, alpha: 1.0),
            innerShirtColor: nil,
            hasSunglasses: true,
            hasLongHair: false
        ),
        // Variant 4: Sporty Teen with Orange Hoodie
        CustomerVariantColors(
            name: "Sporty Teen",
            skinColor: UIColor(red: 0.88, green: 0.72, blue: 0.58, alpha: 1.0),
            hairColor: UIColor(red: 0.18, green: 0.62, blue: 0.55, alpha: 1.0),
            shirtColor: UIColor(red: 0.96, green: 0.48, blue: 0.22, alpha: 1.0),
            innerShirtColor: UIColor(white: 0.98, alpha: 1.0),
            hasSunglasses: false,
            hasLongHair: false
        )
    ]

    private static func makePastelMaterial(_ color: UIColor, roughness: CGFloat = 0.55) -> SCNMaterial {
        let mat = SCNMaterial()
        mat.diffuse.contents = color
        mat.roughness.contents = roughness
        mat.lightingModel = .physicallyBased
        return mat
    }

    static func createCustomerNode(variantIndex: Int = 0, isThumbsUp: Bool = false) -> SCNNode {
        let variant = variants[variantIndex % variants.count]
        let root = SCNNode()
        root.name = "customerRoot"

        // Smooth Rounded Capsule Torso
        let torsoGeo = SCNCapsule(capRadius: 0.27, height: 0.72)
        torsoGeo.materials = [makePastelMaterial(variant.shirtColor, roughness: 0.65)]
        let torsoNode = SCNNode(geometry: torsoGeo)
        torsoNode.scale = SCNVector3(1.05, 1.0, 0.62)
        torsoNode.position = SCNVector3(0, -0.02, 0)
        root.addChildNode(torsoNode)

        // Inner shirt (if dual layer, e.g. jacket) or White Collar
        if let innerColor = variant.innerShirtColor {
            let innerGeo = SCNCapsule(capRadius: 0.12, height: 0.60)
            innerGeo.materials = [makePastelMaterial(innerColor, roughness: 0.65)]
            let innerNode = SCNNode(geometry: innerGeo)
            innerNode.position = SCNVector3(0, 0.0, 0.04)
            root.addChildNode(innerNode)
        } else {
            let collarGeo = SCNSphere(radius: 0.13)
            collarGeo.materials = [makePastelMaterial(.white, roughness: 0.55)]
            let collarNode = SCNNode(geometry: collarGeo)
            collarNode.scale = SCNVector3(1.0, 0.35, 0.85)
            collarNode.position = SCNVector3(0, 0.27, 0.01)
            root.addChildNode(collarNode)
        }

        // Smooth Neck
        let neckGeo = SCNCapsule(capRadius: 0.075, height: 0.22)
        neckGeo.materials = [makePastelMaterial(variant.skinColor, roughness: 0.55)]
        let neckNode = SCNNode(geometry: neckGeo)
        neckNode.position = SCNVector3(0, 0.36, 0)
        root.addChildNode(neckNode)

        // Head Group (for happy nodding / sad droop animation)
        let headGroup = SCNNode()
        headGroup.position = SCNVector3(0, 0.60, 0)
        root.addChildNode(headGroup)

        // Smooth Rounded Oval Head
        let headGeo = SCNSphere(radius: 0.215)
        headGeo.segmentCount = 24
        headGeo.materials = [makePastelMaterial(variant.skinColor, roughness: 0.50)]
        let headNode = SCNNode(geometry: headGeo)
        headNode.scale = SCNVector3(0.98, 1.04, 0.90)
        headGroup.addChildNode(headNode)

        // Rosy Pastel Cheeks
        let cheekMat = makePastelMaterial(UIColor(red: 1.0, green: 0.58, blue: 0.68, alpha: 1.0), roughness: 0.6)
        let cheekGeo = SCNSphere(radius: 0.04)
        cheekGeo.materials = [cheekMat]
        let leftCheek = SCNNode(geometry: cheekGeo)
        leftCheek.scale = SCNVector3(1.0, 0.65, 0.4)
        leftCheek.position = SCNVector3(-0.11, -0.05, 0.165)
        headGroup.addChildNode(leftCheek)

        let rightCheek = leftCheek.clone()
        rightCheek.position = SCNVector3(0.11, -0.05, 0.165)
        headGroup.addChildNode(rightCheek)

        // Cute Smile / Sad Mouth
        let mouthGeo = SCNSphere(radius: 0.032)
        mouthGeo.materials = [makePastelMaterial(UIColor(red: 0.85, green: 0.34, blue: 0.44, alpha: 1.0), roughness: 0.4)]
        let mouthNode = SCNNode(geometry: mouthGeo)
        mouthNode.scale = SCNVector3(isThumbsUp ? 1.4 : 0.9, isThumbsUp ? 0.6 : 0.4, 0.4)
        mouthNode.position = SCNVector3(0, isThumbsUp ? -0.095 : -0.115, 0.18)
        headGroup.addChildNode(mouthNode)

        // Smooth Hair Dome
        let hairMat = makePastelMaterial(variant.hairColor, roughness: 0.55)
        let hairDomeGeo = SCNSphere(radius: 0.225)
        hairDomeGeo.segmentCount = 22
        hairDomeGeo.materials = [hairMat]
        let hairDome = SCNNode(geometry: hairDomeGeo)
        hairDome.scale = SCNVector3(1.02, 0.82, 0.96)
        hairDome.position = SCNVector3(0, 0.08, -0.02)
        headGroup.addChildNode(hairDome)

        // Cute Front Bangs
        let bangGeo = SCNSphere(radius: 0.11)
        bangGeo.materials = [hairMat]
        let bangLeft = SCNNode(geometry: bangGeo)
        bangLeft.scale = SCNVector3(1.0, 0.55, 0.72)
        bangLeft.eulerAngles = SCNVector3(0, 0, 0.28)
        bangLeft.position = SCNVector3(-0.09, 0.13, 0.12)
        headGroup.addChildNode(bangLeft)

        let bangRight = SCNNode(geometry: bangGeo)
        bangRight.scale = SCNVector3(1.0, 0.55, 0.72)
        bangRight.eulerAngles = SCNVector3(0, 0, -0.28)
        bangRight.position = SCNVector3(0.09, 0.13, 0.12)
        headGroup.addChildNode(bangRight)

        if variant.hasLongHair {
            let lockGeo = SCNCapsule(capRadius: 0.055, height: 0.38)
            lockGeo.materials = [hairMat]
            let hairLeft = SCNNode(geometry: lockGeo)
            hairLeft.position = SCNVector3(-0.20, -0.12, -0.02)
            hairLeft.eulerAngles = SCNVector3(0, 0, 0.12)
            headGroup.addChildNode(hairLeft)

            let hairRight = hairLeft.clone()
            hairRight.position = SCNVector3(0.20, -0.12, -0.02)
            hairRight.eulerAngles = SCNVector3(0, 0, -0.12)
            headGroup.addChildNode(hairRight)
        }

        // Stylish Rounded Sunglasses OR Cute Glossy Eyes
        if variant.hasSunglasses {
            let glassMat = makePastelMaterial(UIColor(red: 0.14, green: 0.14, blue: 0.18, alpha: 1.0), roughness: 0.15)
            let lensGeo = SCNSphere(radius: 0.068)
            lensGeo.materials = [glassMat]
            let leftLens = SCNNode(geometry: lensGeo)
            leftLens.scale = SCNVector3(1.05, 0.72, 0.38)
            leftLens.position = SCNVector3(-0.082, 0.01, 0.18)
            headGroup.addChildNode(leftLens)

            let rightLens = leftLens.clone()
            rightLens.position = SCNVector3(0.082, 0.01, 0.18)
            headGroup.addChildNode(rightLens)
        } else {
            let eyeMat = makePastelMaterial(UIColor(red: 0.12, green: 0.12, blue: 0.16, alpha: 1.0), roughness: 0.12)
            let eyeGeo = SCNSphere(radius: 0.028)
            eyeGeo.materials = [eyeMat]
            let leftEye = SCNNode(geometry: eyeGeo)
            leftEye.scale = SCNVector3(1.0, 1.15, 0.6)
            leftEye.position = SCNVector3(-0.078, 0.015, 0.182)
            headGroup.addChildNode(leftEye)

            let rightEye = leftEye.clone()
            rightEye.position = SCNVector3(0.078, 0.015, 0.182)
            headGroup.addChildNode(rightEye)
        }

        if isThumbsUp {
            let nodDown = SCNAction.rotateBy(x: 0.18, y: 0, z: 0, duration: 0.24)
            let nodUp = SCNAction.rotateBy(x: -0.18, y: 0, z: 0, duration: 0.24)
            headGroup.runAction(SCNAction.repeatForever(SCNAction.sequence([nodDown, nodUp])))
        } else {
            headGroup.eulerAngles = SCNVector3(0.28, 0, 0)
            let shakeL = SCNAction.rotateBy(x: 0, y: 0.10, z: 0, duration: 0.45)
            let shakeR = SCNAction.rotateBy(x: 0, y: -0.20, z: 0, duration: 0.90)
            let shakeBack = SCNAction.rotateBy(x: 0, y: 0.10, z: 0, duration: 0.45)
            headGroup.runAction(SCNAction.repeatForever(SCNAction.sequence([shakeL, shakeR, shakeBack])))
        }

        let skinMat = makePastelMaterial(variant.skinColor, roughness: 0.50)

        // Left Arm (Smooth Capsule + Rounded Hand holding cone)
        let leftArmGeo = SCNCapsule(capRadius: 0.058, height: 0.38)
        leftArmGeo.materials = [skinMat]
        let leftArmNode = SCNNode(geometry: leftArmGeo)
        leftArmNode.position = SCNVector3(-0.34, -0.05, 0.15)
        leftArmNode.eulerAngles = SCNVector3(-Float.pi / 4.0, 0, Float.pi / 12.0)
        root.addChildNode(leftArmNode)

        let handGeo = SCNSphere(radius: 0.062)
        handGeo.materials = [skinMat]
        let leftHand = SCNNode(geometry: handGeo)
        leftHand.position = SCNVector3(-0.34, -0.16, 0.24)
        root.addChildNode(leftHand)

        // Right Arm (Thumbs up with rounded fist & thumb if 3 stars, else resting)
        let rightArmGeo = SCNCapsule(capRadius: 0.058, height: 0.38)
        rightArmGeo.materials = [skinMat]
        let rightArmNode = SCNNode(geometry: rightArmGeo)

        if isThumbsUp {
            rightArmNode.position = SCNVector3(0.36, 0.08, 0.18)
            rightArmNode.eulerAngles = SCNVector3(Float.pi / 2.5, 0, -Float.pi / 10.0)

            let rightFist = SCNNode(geometry: handGeo)
            rightFist.position = SCNVector3(0.37, 0.22, 0.23)
            root.addChildNode(rightFist)

            let thumbGeo = SCNCapsule(capRadius: 0.028, height: 0.10)
            thumbGeo.materials = [skinMat]
            let thumbNode = SCNNode(geometry: thumbGeo)
            thumbNode.position = SCNVector3(0.37, 0.31, 0.24)
            root.addChildNode(thumbNode)
        } else {
            rightArmNode.position = SCNVector3(0.35, -0.12, 0.05)
            rightArmNode.eulerAngles = SCNVector3(-Float.pi / 10.0, 0, -Float.pi / 16.0)

            let rightHand = SCNNode(geometry: handGeo)
            rightHand.position = SCNVector3(0.37, -0.28, 0.06)
            root.addChildNode(rightHand)
        }
        root.addChildNode(rightArmNode)

        return root
    }

    static func createDollarBillsNode(count: Int = 14) -> SCNNode {
        let parent = SCNNode()
        parent.name = "dollarBillsParent"

        let billWidth: CGFloat = 0.18
        let billHeight: CGFloat = 0.09
        let billColor = UIColor(red: 0.32, green: 0.72, blue: 0.42, alpha: 1.0)

        for _ in 0..<count {
            let billGeo = SCNPlane(width: billWidth, height: billHeight)
            billGeo.firstMaterial?.diffuse.contents = billColor
            billGeo.firstMaterial?.isDoubleSided = true

            let billNode = SCNNode(geometry: billGeo)
            let startX = Float.random(in: -0.45...0.45)
            let startY = Float.random(in: 1.2...2.2)
            let startZ = Float.random(in: -0.2...0.3)
            billNode.position = SCNVector3(startX, startY, startZ)
            billNode.eulerAngles = SCNVector3(
                Float.random(in: 0...Float.pi * 2),
                Float.random(in: 0...Float.pi * 2),
                Float.random(in: 0...Float.pi * 2)
            )

            // Falling physics action
            let fallDuration = Double.random(in: 1.0...1.6)
            let targetY = Float.random(in: -0.80 ... -0.68)
            let moveAction = SCNAction.move(to: SCNVector3(startX + Float.random(in: -0.1...0.1), targetY, startZ + Float.random(in: -0.1...0.1)), duration: fallDuration)
            moveAction.timingMode = .easeOut
            let rotateAction = SCNAction.rotateBy(
                x: CGFloat(Float.random(in: 1...4)),
                y: CGFloat(Float.random(in: 1...4)),
                z: CGFloat(Float.random(in: 1...3)),
                duration: fallDuration
            )
            billNode.runAction(SCNAction.group([moveAction, rotateAction]))

            parent.addChildNode(billNode)
        }

        return parent
    }
}
