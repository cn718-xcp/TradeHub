package com.buka.common.pojo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "AI商品文案生成响应DTO")
public class ContentGenerateResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "生成的商品标题（优化版）", example = "【95新】iPhone 13 Pro 128G 电池健康90% 配件齐全")
    private String optimizedTitle;

    @Schema(description = "生成的商品描述文案", 
            example = "📱 出售自用iPhone 13 Pro 128G\n\n✨ 商品状态：\n• 成色：95新，外观几乎无磨损\n• 电池：健康度90%，续航依然强劲\n• 功能：所有功能正常，无维修史\n\n🎁 配件清单：\n原装充电器、数据线、包装盒齐全\n\n💡 转手原因：换新机了，低价出给需要的朋友\n\n⚠️ 瑕疵说明：屏幕有轻微划痕，完全不影响使用\n\n✅ 诚信卖家，支持验货，非诚勿扰！")
    private String description;

    @Schema(description = "推荐标签（用逗号分隔）", example = "95新,配件齐全,电池健康,无维修")
    private String tags;

    @Schema(description = "文案风格", example = "详细友好")
    private String styleDescription;
}
