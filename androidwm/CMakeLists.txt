cmake_minimum_required(VERSION 3.22.1)
project(AndroidWM LANGUAGES CXX)

add_library(Watermark SHARED src/main/cpp/Watermark.cpp)
target_link_libraries(Watermark PRIVATE log)
