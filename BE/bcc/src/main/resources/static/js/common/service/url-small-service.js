(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('urlSmallService', function() {
        this.changeUrlImageToIcon = function(url) {
			// handle exception small image
            if(url && url.indexOf('/model/') >= 0 && url.indexOf('smallImage') < 0){
                var arrUrl = url.split('/');
                var urlToIcon = '';
                for(var i = 0; i < arrUrl.length ; i++){
                    if(i == arrUrl.length - 1){
                        urlToIcon += 'smallImage/' +  arrUrl[i];
                    }else{
                        urlToIcon += arrUrl[i] + '/';
                    }
                }
                return urlToIcon;
            }
            return url;
        }

        this.changeListUrlImageToIcon = function (cast) {
            if (cast) {
                for (var i = 0; i < cast.length; i++) {
                    cast[i].bmsImageHash1 =  this.changeUrlImageToIcon(cast[i].bmsImageHash1);
                }
            }
            return cast;
        };

        this.removeUrlSmallImage = function (url) {
            if(url && url.indexOf('/model/') >= 0 && url.indexOf('/smallImage/') > 0){
                return url.replace('/smallImage','');
            }
            return url;
        };
    });
})();