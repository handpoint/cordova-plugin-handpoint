#!/usr/bin/env python3
"""Fails when the line coverage of a JaCoCo XML report is below a minimum.

Usage: check-line-coverage.py REPORT_XML MINIMUM_PERCENT

The percentage is rounded down, so a report with 63.2% passes a minimum of 63.
"""
import sys
import xml.etree.ElementTree as ET


def line_coverage(report_path):
    root = ET.parse(report_path).getroot()
    for counter in root.findall("counter"):
        if counter.get("type") == "LINE":
            covered = int(counter.get("covered"))
            missed = int(counter.get("missed"))
            return covered, covered + missed
    raise SystemExit("The report %s has no LINE counter." % report_path)


def main(argv):
    if len(argv) != 3:
        raise SystemExit(__doc__)
    covered, total = line_coverage(argv[1])
    minimum = int(argv[2])
    percent = covered * 100 // total
    print("Line coverage: %d of %d lines (%d%%). Minimum: %d%%." % (covered, total, percent, minimum))
    if percent < minimum:
        print("::error::The line coverage %d%% is below the minimum %d%%." % (percent, minimum))
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
