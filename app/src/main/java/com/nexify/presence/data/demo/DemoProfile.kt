package com.nexify.presence.data.demo

data class DemoProfile(
    val displayName: String,
    val username: String,
    val userId: String,
    val about: String,
    val avatarMonogram: String,
)

data class DemoActivity(
    val name: String,
    val details: String,
    val state: String,
)

val demoProfile = DemoProfile(
    displayName = "Avery Chen",
    username = "avery.codes",
    userId = "000000000000000000",
    about = "Building little things with big energy.",
    avatarMonogram = "AC",
)

val demoActivity = DemoActivity(
    name = "Midnight Studio",
    details = "Designing something new",
    state = "Late night session",
)
