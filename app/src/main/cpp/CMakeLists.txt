cmake_minimum_required(VERSION 3.22.1)
project(danznode)
add_library(libnode SHARED IMPORTED)
set_target_properties(libnode PROPERTIES IMPORTED_LOCATION
    ${CMAKE_SOURCE_DIR}/../../jniLibs/${ANDROID_ABI}/libnode.so)
add_library(danznode SHARED native-lib.cpp)
target_include_directories(danznode PRIVATE ${CMAKE_SOURCE_DIR}/../../../libnode/include/node)
find_library(log-lib log)
target_link_libraries(danznode libnode ${log-lib})
