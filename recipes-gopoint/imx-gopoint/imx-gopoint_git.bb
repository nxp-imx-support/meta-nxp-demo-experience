SUMMARY = "GoPoint for i.MX Application Processors"
DESCRIPTION = "Launcher for GoPoint for i.MX Application Processors"
LICENSE = "Proprietary"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=d8ff2d641cc45adce1b1882be29d1e35"

NXP_DEMO_SRC ?= "git://github.com/nxp-imx-support/nxp-demo-experience.git;protocol=https"
NXP_DEMO_BRANCH ?= "lf-6.18.54_2.2.0"
NXP_DEMO_SRCREV ?= "0e5225ff081e8aa5069e0e27c8eaa271cb3597d2"

PV = "${NXP_DEMO_BRANCH}+git${NXP_DEMO_SRCREV}"

SRC_URI = "${NXP_DEMO_SRC};branch=${NXP_DEMO_BRANCH};name=nxp-demo-experience"
SRCREV = "${NXP_DEMO_SRCREV}"

SCRIPTS_DIR = "${S}/scripts"
SCRIPTS_INSTALL_DIR = "${GPNT_APPS_FOLDER}/scripts/wifi/"

DEPENDS += " \
    qtbase \
    qtdeclarative \
    qtdeclarative-native \
    ncurses \
"

inherit pkgconfig qt6-cmake
EXTRA_OECMAKE = "-DCMAKE_BUILD_TYPE=Release -DCMAKE_EXPORT_COMPILE_COMMANDS=ON"

RDEPENDS:${PN} += " qtbase \
    qtdeclarative \
    ncurses \
    qt5compat \
    bash \
"

do_install() {
    install -d -m 755 ${D}${bindir}
    install -d -m 755 ${D}${SCRIPTS_INSTALL_DIR}

    install ${B}/gopoint ${D}${bindir}
    for f in ${SCRIPTS_DIR}/*.sh; do
        install -m 0755 "$f" ${D}${SCRIPTS_INSTALL_DIR}/
    done
}

FILES:${PN} += "${bindir}/gopoint ${GPNT_APPS_FOLDER} ${SCRIPTS_INSTALL_DIR}"
