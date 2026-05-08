package com.designet.monitoring.projects;

public enum CiTool {
    GITHUB_ACTIONS,
    GITLAB_CI,
    JENKINS,

    /** Backward-compatible old value. Prefer GITHUB_ACTIONS for new projects. */
    GITHUB
}
