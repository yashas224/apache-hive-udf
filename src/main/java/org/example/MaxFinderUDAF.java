package org.example;

import org.apache.hadoop.hive.ql.exec.UDAFEvaluator;
import org.apache.hadoop.hive.ql.exec.UDAF;
import org.apache.hadoop.hive.serde2.io.DoubleWritable;

public class MaxFinderUDAF extends UDAF {

  public static class maxevaluator implements UDAFEvaluator {

    public void init() {
      partialResult = null;
    }

    private DoubleWritable partialResult;

    public boolean iterate(DoubleWritable value) {
      if(value == null) {
        return true;
      }
      if(partialResult == null) {
        partialResult = new DoubleWritable();
      }

      partialResult.set(Math.max(value.get(), partialResult.get()));
      return true;
    }

    public DoubleWritable terminatePartial() {
      return partialResult;
    }

    public boolean merge(DoubleWritable other) {
      return iterate(other);
    }

    public DoubleWritable terminate() {
      return partialResult;
    }
  }
}

//  HIVE CLI result
/*

hive> select * from sales_data;
OK
1	2	2	2016-01-17	1299.45
2	1	1	2016-01-17	2342.33
3	1	2	2016-01-17	4543.98
4	2	4	2016-01-17	5102.05
5	1	4	2016-01-17	5673.01
6	1	3	2016-01-17	6345.10
7	2	1	2016-01-17	8902.65
8	2	3	2016-01-17	9114.67
9	2	2	2016-01-18	1621.58
10	1	2	2016-01-18	2433.76
11	2	3	2016-01-18	3644.33
12	1	4	2016-01-18	5316.89
13	1	3	2016-01-18	7455.67
14	1	1	2016-01-18	8236.33
15	2	4	2016-01-18	8988.64
16	2	1	2016-01-18	9456.01
Time taken: 0.076 seconds, Fetched: 16 row(s)
hive> select MaxFinderUDAF(revenue) from sales_data;

Query ID = 25b9-4002-99f6-124a4943846d
Total jobs = 1
Launching Job 1 out of 1
Number of reduce tasks determined at compile time: 1
In order to change the average load for a reducer (in bytes):
  set hive.exec.reducers.bytes.per.reducer=<number>
In order to limit the maximum number of reducers:
  set hive.exec.reducers.max=<number>
In order to set a constant number of reducers:
  set mapreduce.job.reduces=<number>
Starting Job = job_1755465649992_0020
Hadoop job information for Stage-1: number of mappers: 1; number of reducers: 1
2025-08-19 18:56:03,911 Stage-1 map = 0%,  reduce = 0%
2025-08-19 18:56:08,083 Stage-1 map = 100%,  reduce = 0%
2025-08-19 18:56:13,254 Stage-1 map = 100%,  reduce = 100%
Ended Job = job_1755465649992_0020
MapReduce Jobs Launched:
Stage-Stage-1: Map: 1  Reduce: 1   HDFS Read: 9889 HDFS Write: 107 SUCCESS
Total MapReduce CPU Time Spent: 0 msec
OK
9456.01
Time taken: 16.72 seconds, Fetched: 1 row(s)


 */