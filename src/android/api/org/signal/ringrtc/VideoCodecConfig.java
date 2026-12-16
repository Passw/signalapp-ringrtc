/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.ringrtc;

import androidx.annotation.NonNull;

import java.util.Objects;

public class VideoCodecConfig {
  public boolean hardwareEncode;
  public boolean hardwareDecode;
  public boolean softwareEncode;
  public boolean softwareDecode;

  public VideoCodecConfig() {
    this(false, false, false, false);
  }

  public VideoCodecConfig(boolean hardwareEncode,
                          boolean hardwareDecode,
                          boolean softwareEncode,
                          boolean softwareDecode) {
    this.hardwareEncode = hardwareEncode;
    this.hardwareDecode = hardwareDecode;
    this.softwareEncode = softwareEncode;
    this.softwareDecode = softwareDecode;
  }

  public VideoCodecConfig(@NonNull VideoCodecConfig other) {
    this(other.hardwareEncode, other.hardwareDecode, other.softwareEncode, other.softwareDecode);
  }

  boolean isEncodeEnabled() {
    return hardwareEncode || softwareEncode;
  }

  boolean isDecodeEnabled() {
    return hardwareDecode || softwareDecode;
  }

  /**
   * Returns a new VideoCodecConfig with each flag enabled only if it is enabled in both configs.
   */
  @NonNull
  VideoCodecConfig intersect(@NonNull VideoCodecConfig other) {
    return new VideoCodecConfig(hardwareEncode && other.hardwareEncode,
                                hardwareDecode && other.hardwareDecode,
                                softwareEncode && other.softwareEncode,
                                softwareDecode && other.softwareDecode);
  }

  @Override
  public String toString() {
    return "VideoCodecConfig{" +
           "hardwareEncode=" + hardwareEncode +
           ", hardwareDecode=" + hardwareDecode +
           ", softwareEncode=" + softwareEncode +
           ", softwareDecode=" + softwareDecode +
           "}";
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    VideoCodecConfig that = (VideoCodecConfig) o;
    return hardwareEncode == that.hardwareEncode &&
           hardwareDecode == that.hardwareDecode &&
           softwareEncode == that.softwareEncode &&
           softwareDecode == that.softwareDecode;
  }

  @Override
  public int hashCode() {
    return Objects.hash(hardwareEncode, hardwareDecode, softwareEncode, softwareDecode);
  }
}
