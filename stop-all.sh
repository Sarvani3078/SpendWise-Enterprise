#!/usr/bin/env bash
pkill -f "target/.*-1.0.0.jar" && echo "All SpendWise services stopped." || echo "Nothing was running."
