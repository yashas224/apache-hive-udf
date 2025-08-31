package org.example;

import org.apache.hadoop.hive.ql.exec.Description;
import org.apache.hadoop.hive.ql.exec.UDFArgumentException;
import org.apache.hadoop.hive.ql.exec.UDFArgumentLengthException;
import org.apache.hadoop.hive.ql.metadata.HiveException;
import org.apache.hadoop.hive.ql.udf.UDFType;
import org.apache.hadoop.hive.ql.udf.generic.GenericUDF;
import org.apache.hadoop.hive.serde2.objectinspector.ListObjectInspector;
import org.apache.hadoop.hive.serde2.objectinspector.ObjectInspector;
import org.apache.hadoop.hive.serde2.objectinspector.primitive.PrimitiveObjectInspectorFactory;
import org.apache.hadoop.hive.serde2.objectinspector.primitive.StringObjectInspector;

import java.util.List;

@UDFType(deterministic = true)

@Description(
   name = "containsString",
   value = "_FUNC_(List<T>,T) - Checks if a string is present in a list of strings ",
   extended = "Example:\n" +
      "  > SELECT containsString(List('ab','cd'),'ab') FROM authors a;\n" +
      "   TRUE "
)
class ContainsString extends GenericUDF {

  ListObjectInspector listOI;
  StringObjectInspector stringOI;

  @Override
  public String getDisplayString(String[] arg0) {
    return "check if the list contains the string";
  }

  @Override
  public ObjectInspector initialize(ObjectInspector[] arguments) throws UDFArgumentException {
    if(arguments.length != 2) {
      throw new UDFArgumentLengthException("arrayContainsExample only takes 2 arguments: List<T>, T");
    }
    // Check  received  object types.
    ObjectInspector a = arguments[0];
    ObjectInspector b = arguments[1];
    if(!(a instanceof ListObjectInspector) || !(b instanceof StringObjectInspector)) {
      throw new UDFArgumentException("first argument must be a list / array, second argument must be a string");
    }
    this.listOI = (ListObjectInspector) a;
    this.stringOI = (StringObjectInspector) b;

    // contents of list is string
    if(!(listOI.getListElementObjectInspector() instanceof StringObjectInspector)) {
      throw new UDFArgumentException("first argument must be a list of strings");
    }

    return PrimitiveObjectInspectorFactory.javaBooleanObjectInspector;
  }

  @Override
  public Object evaluate(DeferredObject[] arguments) throws HiveException {

    // get the list and string from the deferred objects using the object inspectors
    List<?> list = this.listOI.getList(arguments[0].get());
    String arg = stringOI.getPrimitiveJavaObject(arguments[1].get());

    if(list == null || arg == null) {
      return null;
    }

    for(Object s : list) {
      String elementStr = stringOI.getPrimitiveJavaObject(s);
      if(arg.equals(elementStr)) return Boolean.TRUE;
    }
    return Boolean.FALSE;
  }
}

/*
hive> select containsString(array('test','maths','amam'),'test');
OK
true
Time taken: 0.062 seconds, Fetched: 1 row(s)


hive> select containsString(array('test','maths','amam'),'test123');
OK
false
Time taken: 0.069 seconds, Fetched: 1 row(s)
hive>

hive> select containsString(array('test','maths','amam'),'maths');
OK
true
Time taken: 0.058 seconds, Fetched: 1 row(s)

hive> select containsString(array('test','maths','amam'),'maths1');
OK
false
Time taken: 0.047 seconds, Fetched: 1 row(s)
hive>

 */