import com.bluezence.stock.constant.NumberConstant;

public class PageSizeCalc {

    public static void main(String[] args) {
        int totalCount = 5204;
        int totalSize = totalCount % NumberConstant.TWENTY == 0 ? totalCount/NumberConstant.TWENTY :
                (totalCount - totalCount % NumberConstant.TWENTY)/NumberConstant.TWENTY;
        System.out.println(totalSize);
//        for (int i = 1; i <= total; i+= NumberConstant.TWENTY) {
//            int pageSize = i + NumberConstant.TWENTY - 1 <= total ? NumberConstant.TWENTY : total - i + 1;
//            System.out.println(pageSize);
////            queue.add(new CollectThread(i, pageSize));
//        }
    }

}
