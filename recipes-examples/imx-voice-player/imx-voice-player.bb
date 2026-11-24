SUMMARY = "i.MX Voice Player for i.MX"
DESCRIPTION = "Recipe for i.MX Voice Player application"
SECTION = "Multimedia"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://${UNPACKDIR}/${BP}/LICENSE.txt;md5=50abc977283affbd6ec84a32b458cb61"
IMX_VOICE_PLAYER_DIR = "${GPNT_APPS_FOLDER}/scripts/multimedia/imx-voiceplayer"

NXP_IMX_VOICEPLAYER_SRC ?= "git://github.com/nxp-imx-support/imx-voiceplayer.git;protocol=https"
SRCBRANCH = "master"
SRCREV = "0f88369c1decfc232dcf99279192518b665845ea"

SRC_URI = "${NXP_IMX_VOICEPLAYER_SRC};branch=${SRCBRANCH} \
          "
S = "${UNPACKDIR}/${BP}/app"

DEMOS ?= ""
DEPENDS += "  packagegroup-qt6-imx qtdeclarative qtconnectivity qtsvg"
RDEPENDS:${PN} += " msgq-voiceplayer bash"

inherit qt6-qmake

do_install() {
    install -d -m 755 ${D}${GPNT_APPS_FOLDER}/scripts/multimedia/imx-voiceplayer
    install ${WORKDIR}/build/VoicePlayer ${D}${IMX_VOICE_PLAYER_DIR}
    
    install ${UNPACKDIR}/${BP}/scripts/connect.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/Enable_VIT_Auto_Start.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/Enable_VoiceSeeker.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/volume.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/init.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/Restore_AFEConfig.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/Config.ini ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/bt-init.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/stop.sh ${D}${IMX_VOICE_PLAYER_DIR}
    install ${UNPACKDIR}/${BP}/scripts/imx-multimedia-sink.conf ${D}${IMX_VOICE_PLAYER_DIR}
}

FILES:${PN} += "${IMX_VOICE_PLAYER_DIR} "

INSANE_SKIP:${PN} += "ldflags"
INSANE_SKIP:${PN}-dev += "dev-elf"
INSANE_SKIP:${PN}-dev += "ldflags"

