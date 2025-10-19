(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.service('castUtilService', function() {
        this.medalImageUrl = function(count,type,color){
            var medalType;
            var extension = ".png";
            //instagramフォロワー数
            if(type == 1){
                medalType = "/images/model/medal/"+color+"/medal_ig";
            //twitterフォロワー数
            }else if(type == 2){
                medalType = "/images/model/medal/"+color+"/medal_tw";
            //起用実績
            }else if(type == 3){
                medalType = "/images/model/medal/"+color+"/medal_achievement";
                if(5 > count && count >= 3){
                    return medalType + "3" + extension;
                }else if(10 > count && count >= 5){
                    return medalType + "5" + extension;
                }else if(count >= 10){
                    return medalType + "10" + extension;
                }else{
                    return "/images/model/medal/"+color+"/off" + extension;
                }
            //平均レスポンス時間
            }else if(type == 4){
                medalType = "/images/model/medal/"+color+"/medal_res";
                if(count == null){
                    return "/images/model/medal/"+color+"/off" + extension;
                }else if(6 >= count){
                    return medalType + "6h" + extension;
                }else if(12 >= count && count > 6){
                    return medalType + "12h" + extension;
                }else if(24 >= count && count > 12){
                    return medalType + "24h" + extension;
                }else{
                    return "/images/model/medal/"+color+"/off" + extension;
                }
            }
            //フォロワー数に応じて表示画像パスを生成
            if(2000 > count && count >= 1000){
                return medalType + "1" + extension;
            }else if(3000 > count && count >= 2000){
                return medalType + "2" + extension;
            }else if(4000 > count && count >= 3000){
                return medalType + "3" + extension;
            }else if(5000 > count && count >= 4000){
                return medalType + "4" + extension;
            }else if(6000 > count && count >= 5000){
                return medalType + "5" + extension;
            }else if(7000 > count && count >= 6000){
                return medalType + "6" + extension;
            }else if(8000 > count && count >= 7000){
                return medalType + "7" + extension;
            }else if(9000 > count && count >= 8000){
                return medalType + "8" + extension;
            }else if(10000 > count && count >= 9000){
                return medalType + "9" + extension;
            }else if(50000 > count && count >= 10000){
                return medalType + "10" + extension;
            }else if(100000 > count && count >= 50000){
                return medalType + "50" + extension;
            }else if(count >= 100000){
                return medalType + "100" + extension;
            }else{
                return "/images/model/medal/"+color+"/off" + extension;
            }
        }

        this.tagImageUrl = function(count,type){
            var extension = ".png";
            var path = "/images/tags/tag_";
            //起用実績
            if(type == 3){
                if(5 > count && count >= 3){
                    return path + "01" + extension;
                }else if(10 > count && count >= 5){
                    return path + "02" + extension;
                }else if(count >= 10){
                    return path + "03" + extension;
                }
            //平均レスポンス時間
            }else if(type == 4){
                if(6 >= count){
                    return path + "04" + extension;
                }else if(12 >= count && count > 6){
                    return path + "05" + extension;
                }else if(24 >= count && count > 12){
                    return path + "06" + extension;
                }
            }
        }
    });
})();