package com.example;

import org.apache.poi.ss.usermodel.*;

import javax.xml.crypto.Data;
import java.io.File;

public class DataUtils
{
    public void getDataSize() throws Exception
    {
        String excel_file_path="./Book1.xlsx";

        Workbook workbook= WorkbookFactory.create(new File(excel_file_path));
        Sheet sheet=workbook.getSheetAt(0);

        System.out.println("Row Count (excluding header)    : "+sheet.getLastRowNum());
        System.out.println("Row Count                       : "+sheet.getPhysicalNumberOfRows());
        System.out.println("Col Count                       : "+sheet.getRow(0).getLastCellNum());
    }

    public void getAllExcelData() throws Exception
    {
        String excel_file_path="./Book1.xlsx";

        Workbook workbook=WorkbookFactory.create(new File(excel_file_path));
        Sheet sheet= workbook.getSheetAt(0);

        for(int i=0;i<=sheet.getLastRowNum();i++)
        {
            Row row= sheet.getRow(i);
            for(int j=0;j<sheet.getRow(0).getLastCellNum();j++)
            {
                Cell cell=row.getCell(j);
                DataFormatter dataFormatter=new DataFormatter();
                String cellValue=dataFormatter.formatCellValue(cell);
                System.out.print("\t"+cellValue);
            }
            System.out.println();
        }
    }

    public int getHeaderColumnIndex(String header_column) throws Exception
    {
        String excel_file_path="./Book1.xlsx";

        Workbook workbook=WorkbookFactory.create(new File(excel_file_path));
        Sheet sheet= workbook.getSheetAt(0);

        for(int i=0;i<sheet.getRow(0).getLastCellNum();i++)
        {
            DataFormatter dataFormatter=new DataFormatter();
            Cell cell=sheet.getRow(0).getCell(i);
            String column_name=dataFormatter.formatCellValue(cell);

            if(column_name.equalsIgnoreCase(header_column))
                return i;
        }
        return -1;
    }

    public String getData(String testCaseName,String columnName) throws Exception
    {
        String excel_file_path="./Book1.xlsx";

        Workbook workbook=WorkbookFactory.create(new File(excel_file_path));
        Sheet sheet= workbook.getSheetAt(0);

        int row_index=-1;
        int col_index=-1;

        DataFormatter dataFormatter=new DataFormatter();

        for(int i=0;i<sheet.getLastRowNum();i++)
        {
            Row row=sheet.getRow(i);
            Cell cell=row.getCell(this.getHeaderColumnIndex("TestCaseName"));

            String data=dataFormatter.formatCellValue(cell);

            if(data.equalsIgnoreCase(testCaseName))
            {
                row_index=i;
            }
            col_index=this.getHeaderColumnIndex(columnName);
        }
        return dataFormatter.formatCellValue(sheet.getRow(row_index).getCell(col_index));
    }

    public static void main(String args[]) throws Exception {
        DataUtils data_utils=new DataUtils();
        data_utils.getDataSize();
        data_utils.getAllExcelData();
        System.out.println(data_utils.getData("TC001","Username"));
    }
}
