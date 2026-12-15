# Signal methodology

The first-pass analyzer operates on a finite window and reports:

- valid sample count;
- median positive inter-sample interval;
- median absolute deviation of intervals divided by the median (reported as jitter %);
- number of intervals larger than 2.5× the larger of expected and observed median interval;
- invalid sample count;
- coefficient of variation of vector magnitude;
- maximum adjacent magnitude change.

The 0–100 index applies explicit deductions to these observations. Thresholds are initial engineering heuristics, not learned or calibrated thresholds. They are not comparable across sensor types, devices, units, or sampling configurations without further calibration.

Decision precedence is conservative: windows with too few valid observations or a majority of invalid samples are rejected; insufficient/strongly irregular windows request recollection; lower-scoring windows request preprocessing; remaining windows are accepted by the current rules.

The initial implementation uses the same magnitude statistics for any three-axis input. A production design should parameterize thresholds by sensor kind and units, account for expected gravity in accelerometer signals, and validate against labelled traces.
