cmake_minimum_required(VERSION 3.22.1)
project("auto")

# 查找系统库
find_library(
        log-lib
        log
)

add_library(${CMAKE_PROJECT_NAME} SHARED native-lib.cpp)

add_library(libquickjs SHARED IMPORTED)
set_target_properties(
        libquickjs
        PROPERTIES IMPORTED_LOCATION
        ${CMAKE_SOURCE_DIR}/../jniLibs/arm64-v8a/libquickjs.so
)

target_link_libraries(
        ${CMAKE_PROJECT_NAME}
        libquickjs
        android
        ${log-lib}
)