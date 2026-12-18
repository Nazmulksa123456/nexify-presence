cmake_minimum_required(VERSION 3.22.1)

project(nexify_presence LANGUAGES CXX)

find_package(discord_partner_sdk REQUIRED CONFIG)

add_library(nexify_presence SHARED discord_presence.cpp)
target_compile_features(nexify_presence PRIVATE cxx_std_20)
target_link_libraries(nexify_presence PRIVATE discord_partner_sdk::discord_partner_sdk)
