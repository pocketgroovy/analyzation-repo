(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastlistEditController',
        ['$scope', '$timeout', 'errorHandler', 'castlistResource', '$modal', '$modalInstance', '$q', 'bootstrapModal', 'hourValue', 'minValueShort', 'tagcastlist', '$window',
        function($scope, $timeout, errorHandler, castlistResource, $modal, $modalInstance, $q, bootstrapModal, hourValue, minValueShort, tagcastlist, $window) {
            var ctrl = this;
            var afterModalMessage;

            // 初期値設定
            ctrl.nowDate = new Date();
            ctrl.hour = hourValue;
            ctrl.min = minValueShort;

            // 時間入力項目の初期値を設定
            ctrl.postingStartTimeHour = '0';
            ctrl.postingStartTimeMin = '0';
            ctrl.postingEndTimeHour = '0';
            ctrl.postingEndTimeMin = '0';
            ctrl.postingStartDate = ctrl.noeDate;

            ctrl.urlCodeError = false;

            ctrl.init = function () {
                ctrl.newFlag = tagcastlist.newFlag;
                if (ctrl.newFlag) {
                    ctrl.tcl = { available: "1", id: 0};
                    ctrl.tcl.genreTagName = tagcastlist.genre.name;
                    ctrl.tcl.tagId = tagcastlist.genre.id;

                    ctrl.editHeader = "Castlist新規登録";
                    ctrl.editButton = "登録";
                    afterModalMessage = "登録が完了しました"
                } else{
                    ctrl.tcl = tagcastlist.cl;
                    ctrl.editHeader = "Castlist編集";
                    ctrl.editButton = "保存";
                    afterModalMessage = "保存が完了しました"
                }
                //clear cache in cloudfront when change image
                if (ctrl.tcl != null) {
                    if (ctrl.tcl.castgenreImage != null){
                        ctrl.tcl.castgenreImage= ctrl.tcl.castgenreImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    if (ctrl.tcl.headerImage != null){
                        ctrl.tcl.headerImage = ctrl.tcl.headerImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                    if (ctrl.tcl.ogImage != null){
                        ctrl.tcl.ogImage = ctrl.tcl.ogImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                    }
                }

                if (ctrl.tcl.postingStartDate) {
                    var postingStartDateTime = dateGet(ctrl.tcl.postingStartDate);
                    ctrl.postingStartDate = new Date(postingStartDateTime.date);
                    ctrl.postingStartTimeHour = String(postingStartDateTime.hour);
                    ctrl.postingStartTimeMin = String(postingStartDateTime.min / 5);
                }
                if (ctrl.tcl.postingEndDate) {
                    var postingEndDateTime = dateGet(ctrl.tcl.postingEndDate);
                    ctrl.postingEndDate = new Date(postingEndDateTime.date);
                    ctrl.postingEndTimeHour = String(postingEndDateTime.hour);
                    ctrl.postingEndTimeMin = String(postingEndDateTime.min / 5);
                }
            }

            ctrl.datePicker = function($event, openFlag){
                // カレンダーUIの設定
                $event.preventDefault();
                $event.stopPropagation();
                $timeout(function () {
                    ctrl[openFlag] = !ctrl[openFlag];
                });
            }

            function dateGet(original){
                // Date型の値を日付・時・分に分解する
                if(original){
                    var dateData = new Date(original);
                    return {
                        date: dateData.getFullYear() + "/" + (dateData.getMonth() + 1) + "/" + dateData.getDate(),
                        hour:  dateData.getHours(),
                        min: dateData.getMinutes()
                    };
                }
            }

            function dateSet(date,hour,min){
                // 日付・時・分をひとつのDate型の値に纏める
                if(!date) return null;
                return moment(Date.parse(date) + (parseInt(hour, 10) * 3600000) + (parseInt(min, 10) * 60000))._d;
            }

            // URLコードチェック
            ctrl.urlCodeCheck = function () {
                if (ctrl.tcl.urlCode != undefined) {
                    castlistResource.check({urlCode: ctrl.tcl.urlCode}, function (data) {
                        ctrl.urlCodeError = data.result;
                    }, function (err) {
                        errorHandler.handle(err);
                    });
                }
            }

            //helpモーダルを生成
            var arrRank = [];
            var message = "";
            ctrl.openHelpModal = function(){
                castlistResource.rank({}, function (data) {
                    arrRank = data.result;
                    if (arrRank.length>0) {
                        var body = "";
                        var header = "参考：登録上位"+ arrRank.length +"件（最大10件までを表示）<br/> "
                                + "<table class='table table-striped'>"
                                + "<tbody><tr>"
                                + "<th class='text-left' style='font-weight:bold;'>優先順位</th>"
                                + "<th class='text-left' style='font-weight:bold;'>Castlist名</th></tr>";
                        var footter = "</tbody></table>";

                        for(var i=0; i<arrRank.length; i++){
                            body += "<tr><td>" + arrRank[i].rank + "</td><td>" + arrRank[i].name + "</td></tr>";
                        }
                        message = header + body + footter;
                    } else {
                        message = "<p>登録されていません。</p>";
                    }

                    bootstrapModal.help('<div>優先順位は、Castlistの上位に表示したい場合に設定します。<br/>' +
                            '最大6桁までの数値が入力できます。<br/>' +
                            '<span style="color: #CE0000">【注意】同じ数値を入力すると意図した優先順に表示されない場合があります。</span>' +
                            '<hr />' +
                            message +
                            '</div>',null,"優先順位の説明",0,0).result.then(function () {
                    });
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            // 保存
            ctrl.save = function() {
                ["ctrl.postingStartTimeHour", "ctrl.postingStartTimeMin",
                 "ctrl.postingEndTimeHour", "ctrl.postingEndTimeMin"
                 ].forEach(function (time) {
                    if(time && time != "null"){
                        time = parseInt(time, 10);
                    }else{
                        time = null;
                    }
                });

                if (ctrl.postingStartDate!=null) {
                    ctrl.tcl.postingStartDate = dateSet(ctrl.postingStartDate, ctrl.postingStartTimeHour, ctrl.min[ctrl.postingStartTimeMin]);
                } else {
                   ctrl.tcl.postingStartDate = null;
                }

                if (ctrl.postingEndDate!=null) {
                    ctrl.tcl.postingEndDate = dateSet(ctrl.postingEndDate, ctrl.postingEndTimeHour, ctrl.min[ctrl.postingEndTimeMin]);
                } else {
                    ctrl.tcl.postingEndDate = null;
                }
                ctrl.tcl.deleteFlag = 0;

                castlistResource.edit(ctrl.tcl, function (data) {
                    bootstrapModal.alert(afterModalMessage).result.then(function () {
                        if (ctrl.newFlag) {
                            $window.location.pathname="/admin/castlist";
                        } else {
                            $window.location.reload();
                        }
                    });
                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            };

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
        }
    ]);
})();