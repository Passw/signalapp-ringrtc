/*
 * Copyright 2026 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.signal.ringrtc;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.webrtc.VideoCodecInfo;

import java.util.Objects;

/**
 * Per-codec video configuration. VP8 is always negotiated, so only its hardware flags have an effect.
 */
public class VideoConfig {
  @NonNull public final VideoCodecConfig vp8;
  @NonNull public final VideoCodecConfig vp9;
  @NonNull public final VideoCodecConfig h265;

  public VideoConfig() {
    this(new VideoCodecConfig(true, true, true, true), new VideoCodecConfig(), new VideoCodecConfig());
  }

  public VideoConfig(@NonNull VideoCodecConfig vp8,
                     @NonNull VideoCodecConfig vp9,
                     @NonNull VideoCodecConfig h265) {
    this.vp8 = vp8;
    this.vp9 = vp9;
    this.h265 = h265;
  }

  public VideoConfig(@NonNull VideoConfig other) {
    this(new VideoCodecConfig(other.vp8), new VideoCodecConfig(other.vp9), new VideoCodecConfig(other.h265));
  }

  @Nullable
  VideoCodecConfig forCodec(@NonNull VideoCodecInfo info) {
    if (Util.isVp8(info)) {
      return vp8;
    }
    if (Util.isVp9(info)) {
      return vp9;
    }
    if (Util.isH265(info)) {
      return h265;
    }
    return null;
  }

  /**
   * Returns a new VideoConfig with each flag enabled only if it is enabled in both configs.
   */
  @NonNull
  VideoConfig intersect(@NonNull VideoConfig other) {
    return new VideoConfig(vp8.intersect(other.vp8), vp9.intersect(other.vp9), h265.intersect(other.h265));
  }

  @Override
  public String toString() {
    return "VideoConfig{" +
           "vp8=" + vp8 +
           ", vp9=" + vp9 +
           ", h265=" + h265 +
           "}";
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    VideoConfig that = (VideoConfig) o;
    return vp8.equals(that.vp8) &&
           vp9.equals(that.vp9) &&
           h265.equals(that.h265);
  }

  @Override
  public int hashCode() {
    return Objects.hash(vp8, vp9, h265);
  }
}
